/*
 * Copyright (c) 2026 Xasmedy
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *     http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */

package org.lidiuma.math.matrix;

import org.lidiuma.math.api.matrix.Matrix3;
import org.lidiuma.math.api.traits.matrix.FloatingMatrix3Ops;
import org.lidiuma.math.api.traits.vector.VectorOps;
import org.lidiuma.math.processor.AliasExclude;
import org.lidiuma.math.processor.FieldAlias;
import org.lidiuma.math.rotation.QuaternionF64;
import org.lidiuma.math.vector.Vec3F64;
import static java.lang.Math.fma;
import static org.lidiuma.math.internal.AnnotationConst.MATRIX_OUT;

public value record Matrix3F64(
        // I'm not using an array because it's an identity object, and this reads and feels better to work with.
        @Override Double m00, @Override Double m01, @Override Double m02,
        @Override Double m10, @Override Double m11, @Override Double m12,
        @Override Double m20, @Override Double m21, @Override Double m22
) implements Matrix3<Double> {

    @FieldAlias(outputClass = MATRIX_OUT)
    public static final Ops OPS = new Ops();
    public static int BYTES = Double.BYTES * 9;
    public static final Matrix3F64 ZERO = new Matrix3F64(
            0d, 0d, 0d,
            0d, 0d, 0d,
            0d, 0d, 0d
    );
    public static final Matrix3F64 ONE = new Matrix3F64(
            1d, 1d, 1d,
            1d, 1d, 1d,
            1d, 1d, 1d
    );
    public static final Matrix3F64 IDENTITY = new Matrix3F64(
            1d, 0d, 0d,
            0d, 1d, 0d,
            0d, 0d, 1d
    );

    /// A constructor creating a specialized matrix from a generic matrix.
    // This method can be a performance sink if used inappropriately.
    public Matrix3F64(Matrix3<Double> matrix3) {
        this(
                matrix3.m00(), matrix3.m01(), matrix3.m02(),
                matrix3.m10(), matrix3.m11(), matrix3.m12(),
                matrix3.m20(), matrix3.m21(), matrix3.m22()
        );
    }

    public static Matrix3F64 of(QuaternionF64 rotation, Vec3F64 scale) {
        final double xs = rotation.x() * 2d, ys = rotation.y() * 2d, zs = rotation.z() * 2d;
        final double wx = rotation.w() * xs, wy = rotation.w() * ys, wz = rotation.w() * zs;
        final double xx = rotation.x() * xs, xy = rotation.x() * ys, xz = rotation.x() * zs;
        final double yy = rotation.y() * ys, yz = rotation.y() * zs, zz = rotation.z() * zs;
        return new Matrix3F64(
                (1d - (yy + zz)) * scale.x(), (xy - wz       ) * scale.y(), (xz + wy       ) * scale.z(),
                (xy + wz       ) * scale.x(), (1d - (xx + zz)) * scale.y(), (yz - wx       ) * scale.z(),
                (xz - wy       ) * scale.x(), (yz + wx       ) * scale.y(), (1d - (xx + yy)) * scale.z()
        );
    }

    public static Matrix3F64 fromColumns(Vec3F64 column0, Vec3F64 column1, Vec3F64 column2) {
        return new Matrix3F64(
                column0.x(), column1.x(), column2.x(),
                column0.y(), column1.y(), column2.y(),
                column0.z(), column1.z(), column2.z()
        );
    }

    public static Matrix3F64 fromRotation(QuaternionF64 rotation) {
        return Matrix3F64.of(rotation, Vec3F64.ONE);
    }

    public static Matrix3F64 fromScale(Vec3F64 scale) {
        return new Matrix3F64(
                scale.x(), 0d, 0d,
                0d, scale.y(), 0d,
                0d, 0d, scale.z()
        );
    }

    public Vec3F64 column0() {
        return new Vec3F64(m00, m10, m20);
    }

    public Vec3F64 column1() {
        return new Vec3F64(m01, m11, m21);
    }

    public Vec3F64 column2() {
        return new Vec3F64(m02, m12, m22);
    }

    public static final value class Ops implements FloatingMatrix3Ops<Matrix3F64, Vec3F64, QuaternionF64, Double> {

        private Ops() {}

        private static Vec3F64 mulCol0(Matrix3F64 op1, double op2M00, double op2M10, double op2M20) {
            return new Vec3F64(
                    fma(op1.m00, op2M00, fma(op1.m01, op2M10, op1.m02 * op2M20)),
                    fma(op1.m10, op2M00, fma(op1.m11, op2M10, op1.m12 * op2M20)),
                    fma(op1.m20, op2M00, fma(op1.m21, op2M10, op1.m22 * op2M20))
            );
        }

        private static Vec3F64 mulCol1(Matrix3F64 op1, double op2M01, double op2M11, double op2M21) {
            return new Vec3F64(
                    fma(op1.m00, op2M01, fma(op1.m01, op2M11, op1.m02 * op2M21)),
                    fma(op1.m10, op2M01, fma(op1.m11, op2M11, op1.m12 * op2M21)),
                    fma(op1.m20, op2M01, fma(op1.m21, op2M11, op1.m22 * op2M21))
            );
        }

        private static Vec3F64 mulCol2(Matrix3F64 op1, double op2M02, double op2M12, double op2M22) {
            return new Vec3F64(
                    fma(op1.m00, op2M02, fma(op1.m01, op2M12, op1.m02 * op2M22)),
                    fma(op1.m10, op2M02, fma(op1.m11, op2M12, op1.m12 * op2M22)),
                    fma(op1.m20, op2M02, fma(op1.m21, op2M12, op1.m22 * op2M22))
            );
        }

        private static Vec3F64 invCol0(double m10, double m11, double m12,
                                       double m20, double m21, double m22) {
            return new Vec3F64(
                    fma(m11, m22, -m12 * m21),
                    fma(m12, m20, -m10 * m22),
                    fma(m10, m21, -m11 * m20)
            );
        }

        private static Vec3F64 invCol1(double m00, double m01, double m02,
                                       double m20, double m21, double m22) {
            return new Vec3F64(
                    fma(m02, m21, -m01 * m22),
                    fma(m00, m22, -m02 * m20),
                    fma(m01, m20, -m00 * m21)
            );
        }

        private static Vec3F64 invCol2(double m00, double m01, double m02,
                                       double m10, double m11, double m12) {
            return new Vec3F64(
                    fma(m01, m12, -m02 * m11),
                    fma(m02, m10, -m00 * m12),
                    fma(m00, m11, -m01 * m10)
            );
        }

        @Override
        @AliasExclude
        public Matrix3F64 of(Double m00, Double m01, Double m02,
                             Double m10, Double m11, Double m12,
                             Double m20, Double m21, Double m22) {
            return new Matrix3F64(
                    m00, m01, m02,
                    m10, m11, m12,
                    m20, m21, m22
            );
        }

        @Override
        @AliasExclude
        public Matrix3F64 of(QuaternionF64 rotation, Vec3F64 scale) {
            return Matrix3F64.of(rotation, scale);
        }

        @Override
        @AliasExclude
        public Matrix3F64 fromColumns(Vec3F64 column0, Vec3F64 column1, Vec3F64 column2) {
            return Matrix3F64.fromColumns(column0, column1, column2);
        }

        @Override
        @AliasExclude
        public Matrix3F64 fromRotation(QuaternionF64 rotation) {
            return Matrix3F64.fromRotation(rotation);
        }

        @Override
        @AliasExclude
        public Matrix3F64 fromScale(Vec3F64 scale) {
            return Matrix3F64.fromScale(scale);
        }

        @Override
        @AliasExclude
        public Matrix3F64 identity() {
            return IDENTITY;
        }

        @Override
        @AliasExclude
        public Matrix3F64 zero() {
            return ZERO;
        }

        @Override
        @AliasExclude
        public Matrix3F64 one() {
            return ONE;
        }

        @Override
        public Vec3F64 column0(Matrix3F64 matrix) {
            return matrix.column0();
        }

        @Override
        public Vec3F64 column1(Matrix3F64 matrix) {
            return matrix.column1();
        }

        @Override
        public Vec3F64 column2(Matrix3F64 matrix) {
            return matrix.column2();
        }

        @Override
        public Matrix3F64 transpose(Matrix3F64 matrix) {
            return new Matrix3F64(
                    matrix.m00, matrix.m10, matrix.m20,
                    matrix.m01, matrix.m11, matrix.m21,
                    matrix.m02, matrix.m12, matrix.m22
            );
        }

        @Override
        public Double determinant(Matrix3F64 matrix) {
            return fma(matrix.m00, fma(matrix.m11, matrix.m22, -matrix.m12 * matrix.m21),
                   fma(-matrix.m01, fma(matrix.m10, matrix.m22, -matrix.m12 * matrix.m20),
                           (matrix.m02 * fma(matrix.m10, matrix.m21, -matrix.m11 * matrix.m20))));
        }

        @Override
        public Matrix3F64 inverse(Matrix3F64 matrix) throws ArithmeticException {

            final double det = determinant(matrix);
            if (det == 0d) throw new ArithmeticException("The matrix cannot be inverted since singular.");

            return multiply(Matrix3F64.fromColumns(
                    invCol0(matrix.m10, matrix.m11, matrix.m12, matrix.m20, matrix.m21, matrix.m22),
                    invCol1(matrix.m00, matrix.m01, matrix.m02, matrix.m20, matrix.m21, matrix.m22),
                    invCol2(matrix.m00, matrix.m01, matrix.m02, matrix.m10, matrix.m11, matrix.m12)
            ), 1d / det);
        }

        @Override
        public Matrix3F64 normalMatrix(Matrix3F64 matrix) throws ArithmeticException {
            return transpose(inverse(matrix));
        }

        @Override
        public boolean isSingular(Matrix3F64 matrix) {
            return determinant(matrix) == 0d;
        }

        @Override
        public Matrix3F64 add(Matrix3F64 matrix1, Matrix3F64 matrix2) {
            return new Matrix3F64(
                    matrix1.m00 + matrix2.m00,
                    matrix1.m01 + matrix2.m01,
                    matrix1.m02 + matrix2.m02,
                    matrix1.m10 + matrix2.m10,
                    matrix1.m11 + matrix2.m11,
                    matrix1.m12 + matrix2.m12,
                    matrix1.m20 + matrix2.m20,
                    matrix1.m21 + matrix2.m21,
                    matrix1.m22 + matrix2.m22
            );
        }

        @Override
        public Matrix3F64 subtract(Matrix3F64 matrix1, Matrix3F64 matrix2) {
            return new Matrix3F64(
                    matrix1.m00 - matrix2.m00,
                    matrix1.m01 - matrix2.m01,
                    matrix1.m02 - matrix2.m02,
                    matrix1.m10 - matrix2.m10,
                    matrix1.m11 - matrix2.m11,
                    matrix1.m12 - matrix2.m12,
                    matrix1.m20 - matrix2.m20,
                    matrix1.m21 - matrix2.m21,
                    matrix1.m22 - matrix2.m22
            );
        }

        @Override
        public Matrix3F64 multiply(Matrix3F64 matrix, Double scalar) {
            return new Matrix3F64(
                    matrix.m00 * scalar,
                    matrix.m01 * scalar,
                    matrix.m02 * scalar,
                    matrix.m10 * scalar,
                    matrix.m11 * scalar,
                    matrix.m12 * scalar,
                    matrix.m20 * scalar,
                    matrix.m21 * scalar,
                    matrix.m22 * scalar
            );
        }

        @Override
        public Vec3F64 multiply(Matrix3F64 matrix, Vec3F64 vector) {
            return new Vec3F64(
                    fma(matrix.m00, vector.x(), fma(matrix.m01, vector.y(), matrix.m02 * vector.z())),
                    fma(matrix.m10, vector.x(), fma(matrix.m11, vector.y(), matrix.m12 * vector.z())),
                    fma(matrix.m20, vector.x(), fma(matrix.m21, vector.y(), matrix.m22 * vector.z()))
            );
        }

        @Override
        public Matrix3F64 multiply(Matrix3F64 matrix1, Matrix3F64 matrix2) {
            return fromColumns(
                    mulCol0(matrix1, matrix2.m00, matrix2.m10, matrix2.m20),
                    mulCol1(matrix1, matrix2.m01, matrix2.m11, matrix2.m21),
                    mulCol2(matrix1, matrix2.m02, matrix2.m12, matrix2.m22)
            );
        }

        @Override
        public Matrix3F64 divide(Matrix3F64 matrix1, Matrix3F64 matrix2) throws ArithmeticException {
            return multiply(matrix1, inverse(matrix2));
        }

        @Override
        public Matrix3F64 remainder(Matrix3F64 matrix1, Matrix3F64 matrix2) {
            return new Matrix3F64(
                    matrix1.m00 % matrix2.m00,
                    matrix1.m01 % matrix2.m01,
                    matrix1.m02 % matrix2.m02,
                    matrix1.m10 % matrix2.m10,
                    matrix1.m11 % matrix2.m11,
                    matrix1.m12 % matrix2.m12,
                    matrix1.m20 % matrix2.m20,
                    matrix1.m21 % matrix2.m21,
                    matrix1.m22 % matrix2.m22
            );
        }

        @Override
        public Matrix3F64 negated(Matrix3F64 matrix) {
            return new Matrix3F64(
                    -matrix.m00, -matrix.m01, -matrix.m02,
                    -matrix.m10, -matrix.m11, -matrix.m12,
                    -matrix.m20, -matrix.m21, -matrix.m22
            );
        }

        @Override
        @AliasExclude
        public VectorOps<Vec3F64, Double> vectorOps() {
            return Vec3F64.OPS;
        }
    }
}
