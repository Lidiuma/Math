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
import org.lidiuma.math.rotation.QuaternionF32;
import org.lidiuma.math.vector.Vec3F32;
import static java.lang.Math.fma;
import static org.lidiuma.math.internal.AnnotationConst.MATRIX_OUT;

public value record Matrix3F32(
        // I'm not using an array because it's an identity object, and this reads and feels better to work with.
        @Override Float m00, @Override Float m01, @Override Float m02,
        @Override Float m10, @Override Float m11, @Override Float m12,
        @Override Float m20, @Override Float m21, @Override Float m22
) implements Matrix3<Float> {

    @FieldAlias(outputClass = MATRIX_OUT)
    public static final Ops OPS = new Ops();
    public static int BYTES = Float.BYTES * 9;
    public static final Matrix3F32 ZERO = new Matrix3F32(
            0f, 0f, 0f,
            0f, 0f, 0f,
            0f, 0f, 0f
    );
    public static final Matrix3F32 ONE = new Matrix3F32(
            1f, 1f, 1f,
            1f, 1f, 1f,
            1f, 1f, 1f
    );
    public static final Matrix3F32 IDENTITY = new Matrix3F32(
            1f, 0f, 0f,
            0f, 1f, 0f,
            0f, 0f, 1f
    );

    /// A constructor creating a specialized matrix from a generic matrix.
    // This method can be a performance sink if used inappropriately.
    public Matrix3F32(Matrix3<Float> matrix3) {
        this(
                matrix3.m00(), matrix3.m01(), matrix3.m02(),
                matrix3.m10(), matrix3.m11(), matrix3.m12(),
                matrix3.m20(), matrix3.m21(), matrix3.m22()
        );
    }

    public static Matrix3F32 of(QuaternionF32 rotation, Vec3F32 scale) {
        final float xs = rotation.x() * 2f, ys = rotation.y() * 2f, zs = rotation.z() * 2f;
        final float wx = rotation.w() * xs, wy = rotation.w() * ys, wz = rotation.w() * zs;
        final float xx = rotation.x() * xs, xy = rotation.x() * ys, xz = rotation.x() * zs;
        final float yy = rotation.y() * ys, yz = rotation.y() * zs, zz = rotation.z() * zs;
        return new Matrix3F32(
                (1f - (yy + zz)) * scale.x(), (xy - wz       ) * scale.y(), (xz + wy       ) * scale.z(),
                (xy + wz       ) * scale.x(), (1f - (xx + zz)) * scale.y(), (yz - wx       ) * scale.z(),
                (xz - wy       ) * scale.x(), (yz + wx       ) * scale.y(), (1f - (xx + yy)) * scale.z()
        );
    }

    public static Matrix3F32 fromColumns(Vec3F32 column0, Vec3F32 column1, Vec3F32 column2) {
        return new Matrix3F32(
                column0.x(), column1.x(), column2.x(),
                column0.y(), column1.y(), column2.y(),
                column0.z(), column1.z(), column2.z()
        );
    }

    public static Matrix3F32 fromRotation(QuaternionF32 rotation) {
        return Matrix3F32.of(rotation, Vec3F32.ONE);
    }

    public static Matrix3F32 fromScale(Vec3F32 scale) {
        return new Matrix3F32(
                scale.x(), 0f, 0f,
                0f, scale.y(), 0f,
                0f, 0f, scale.z()
        );
    }

    public Vec3F32 column0() {
        return new Vec3F32(m00, m10, m20);
    }

    public Vec3F32 column1() {
        return new Vec3F32(m01, m11, m21);
    }

    public Vec3F32 column2() {
        return new Vec3F32(m02, m12, m22);
    }

    public static final value class Ops implements FloatingMatrix3Ops<Matrix3F32, Vec3F32, QuaternionF32, Float> {

        private Ops() {}

        private static Vec3F32 mulCol0(Matrix3F32 op1, float op2M00, float op2M10, float op2M20) {
            return new Vec3F32(
                    fma(op1.m00, op2M00, fma(op1.m01, op2M10, op1.m02 * op2M20)),
                    fma(op1.m10, op2M00, fma(op1.m11, op2M10, op1.m12 * op2M20)),
                    fma(op1.m20, op2M00, fma(op1.m21, op2M10, op1.m22 * op2M20))
            );
        }

        private static Vec3F32 mulCol1(Matrix3F32 op1, float op2M01, float op2M11, float op2M21) {
            return new Vec3F32(
                    fma(op1.m00, op2M01, fma(op1.m01, op2M11, op1.m02 * op2M21)),
                    fma(op1.m10, op2M01, fma(op1.m11, op2M11, op1.m12 * op2M21)),
                    fma(op1.m20, op2M01, fma(op1.m21, op2M11, op1.m22 * op2M21))
            );
        }

        private static Vec3F32 mulCol2(Matrix3F32 op1, float op2M02, float op2M12, float op2M22) {
            return new Vec3F32(
                    fma(op1.m00, op2M02, fma(op1.m01, op2M12, op1.m02 * op2M22)),
                    fma(op1.m10, op2M02, fma(op1.m11, op2M12, op1.m12 * op2M22)),
                    fma(op1.m20, op2M02, fma(op1.m21, op2M12, op1.m22 * op2M22))
            );
        }

        private static Vec3F32 invCol0(float m10, float m11, float m12,
                                       float m20, float m21, float m22) {
            return new Vec3F32(
                    fma(m11, m22, -m12 * m21),
                    fma(m12, m20, -m10 * m22),
                    fma(m10, m21, -m11 * m20)
            );
        }

        private static Vec3F32 invCol1(float m00, float m01, float m02,
                                       float m20, float m21, float m22) {
            return new Vec3F32(
                    fma(m02, m21, -m01 * m22),
                    fma(m00, m22, -m02 * m20),
                    fma(m01, m20, -m00 * m21)
            );
        }

        private static Vec3F32 invCol2(float m00, float m01, float m02,
                                       float m10, float m11, float m12) {
            return new Vec3F32(
                    fma(m01, m12, -m02 * m11),
                    fma(m02, m10, -m00 * m12),
                    fma(m00, m11, -m01 * m10)
            );
        }

        @Override
        @AliasExclude
        public Matrix3F32 of(Float m00, Float m01, Float m02, 
                             Float m10, Float m11, Float m12,
                             Float m20, Float m21, Float m22) {
            return new Matrix3F32(
                    m00, m01, m02,
                    m10, m11, m12,
                    m20, m21, m22
            );
        }

        @Override
        @AliasExclude
        public Matrix3F32 of(QuaternionF32 rotation, Vec3F32 scale) {
            return Matrix3F32.of(rotation, scale);
        }

        @Override
        @AliasExclude
        public Matrix3F32 fromColumns(Vec3F32 column0, Vec3F32 column1, Vec3F32 column2) {
            return Matrix3F32.fromColumns(column0, column1, column2);
        }

        @Override
        @AliasExclude
        public Matrix3F32 fromRotation(QuaternionF32 rotation) {
            return Matrix3F32.fromRotation(rotation);
        }

        @Override
        @AliasExclude
        public Matrix3F32 fromScale(Vec3F32 scale) {
            return Matrix3F32.fromScale(scale);
        }

        @Override
        @AliasExclude
        public Matrix3F32 identity() {
            return IDENTITY;
        }

        @Override
        @AliasExclude
        public Matrix3F32 zero() {
            return ZERO;
        }

        @Override
        @AliasExclude
        public Matrix3F32 one() {
            return ONE;
        }

        @Override
        public Vec3F32 column0(Matrix3F32 matrix) {
            return matrix.column0();
        }

        @Override
        public Vec3F32 column1(Matrix3F32 matrix) {
            return matrix.column1();
        }

        @Override
        public Vec3F32 column2(Matrix3F32 matrix) {
            return matrix.column2();
        }

        @Override
        public Matrix3F32 transpose(Matrix3F32 matrix) {
            return new Matrix3F32(
                    matrix.m00, matrix.m10, matrix.m20,
                    matrix.m01, matrix.m11, matrix.m21,
                    matrix.m02, matrix.m12, matrix.m22
            );
        }

        @Override
        public Float determinant(Matrix3F32 matrix) {
            return fma(matrix.m00, fma(matrix.m11, matrix.m22, -matrix.m12 * matrix.m21),
                   fma(-matrix.m01, fma(matrix.m10, matrix.m22, -matrix.m12 * matrix.m20),
                           (matrix.m02 * fma(matrix.m10, matrix.m21, -matrix.m11 * matrix.m20))));
        }

        @Override
        public Matrix3F32 inverse(Matrix3F32 matrix) throws ArithmeticException {

            final float det = determinant(matrix);
            if (det == 0f) throw new ArithmeticException("The matrix cannot be inverted since singular.");

            return multiply(Matrix3F32.fromColumns(
                    invCol0(matrix.m10, matrix.m11, matrix.m12, matrix.m20, matrix.m21, matrix.m22),
                    invCol1(matrix.m00, matrix.m01, matrix.m02, matrix.m20, matrix.m21, matrix.m22),
                    invCol2(matrix.m00, matrix.m01, matrix.m02, matrix.m10, matrix.m11, matrix.m12)
            ), 1f / det);
        }

        @Override
        public Matrix3F32 normalMatrix(Matrix3F32 matrix) throws ArithmeticException {
            return transpose(inverse(matrix));
        }

        @Override
        public boolean isSingular(Matrix3F32 matrix) {
            return determinant(matrix) == 0f;
        }

        @Override
        public Matrix3F32 add(Matrix3F32 matrix1, Matrix3F32 matrix2) {
            return new Matrix3F32(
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
        public Matrix3F32 subtract(Matrix3F32 matrix1, Matrix3F32 matrix2) {
            return new Matrix3F32(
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
        public Matrix3F32 multiply(Matrix3F32 matrix, Float scalar) {
            return new Matrix3F32(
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
        public Vec3F32 multiply(Matrix3F32 matrix, Vec3F32 vector) {
            return new Vec3F32(
                    fma(matrix.m00, vector.x(), fma(matrix.m01, vector.y(), matrix.m02 * vector.z())),
                    fma(matrix.m10, vector.x(), fma(matrix.m11, vector.y(), matrix.m12 * vector.z())),
                    fma(matrix.m20, vector.x(), fma(matrix.m21, vector.y(), matrix.m22 * vector.z()))
            );
        }

        @Override
        public Matrix3F32 multiply(Matrix3F32 matrix1, Matrix3F32 matrix2) {
            return fromColumns(
                    mulCol0(matrix1, matrix2.m00, matrix2.m10, matrix2.m20),
                    mulCol1(matrix1, matrix2.m01, matrix2.m11, matrix2.m21),
                    mulCol2(matrix1, matrix2.m02, matrix2.m12, matrix2.m22)
            );
        }

        @Override
        public Matrix3F32 divide(Matrix3F32 matrix1, Matrix3F32 matrix2) throws ArithmeticException {
            return multiply(matrix1, inverse(matrix2));
        }

        @Override
        public Matrix3F32 remainder(Matrix3F32 matrix1, Matrix3F32 matrix2) {
            return new Matrix3F32(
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
        public Matrix3F32 negated(Matrix3F32 matrix) {
            return new Matrix3F32(
                    -matrix.m00, -matrix.m01, -matrix.m02,
                    -matrix.m10, -matrix.m11, -matrix.m12,
                    -matrix.m20, -matrix.m21, -matrix.m22
            );
        }

        @Override
        @AliasExclude
        public VectorOps<Vec3F32, Float> vectorOps() {
            return Vec3F32.OPS;
        }
    }
}
