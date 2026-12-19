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

import org.lidiuma.math.api.matrix.Matrix2;
import org.lidiuma.math.api.traits.matrix.FloatingMatrix2Ops;
import org.lidiuma.math.api.traits.vector.VectorOps;
import org.lidiuma.math.processor.AliasExclude;
import org.lidiuma.math.processor.FieldAlias;
import org.lidiuma.math.rotation.AngleF64;
import org.lidiuma.math.vector.Vec2F64;
import static java.lang.Math.fma;
import static org.lidiuma.math.internal.AnnotationConst.MATRIX_OUT;

public value record Matrix2F64(
        @Override Double m00, @Override Double m01,
        @Override Double m10, @Override Double m11
) implements Matrix2<Double> {

    @FieldAlias(outputClass = MATRIX_OUT)
    public static final Ops OPS = new Ops();
    public static final int BYTES = Double.BYTES * 4;
    public static final Matrix2F64 ZERO = new Matrix2F64(
            0d, 0d,
            0d, 0d
    );
    public static final Matrix2F64 ONE = new Matrix2F64(
            1d, 1d,
            1d, 1d
    );
    public static final Matrix2F64 IDENTITY = new Matrix2F64(
            1d, 0d,
            0d, 1d
    );

    /// A constructor creating a specialized matrix from a generic matrix.
    // This method can be a performance sink if used inappropriately.
    public Matrix2F64(Matrix2<Double> matrix2) {
        this(
                matrix2.m00(), matrix2.m01(),
                matrix2.m10(), matrix2.m11()
        );
    }

    public static Matrix2F64 of(AngleF64 rotation, Vec2F64 scale) {
        final double cos = AngleF64.OPS.cos(rotation);
        final double sin = AngleF64.OPS.sin(rotation);
        return new Matrix2F64(
                cos * scale.x(), -sin * scale.y(),
                sin * scale.x(),  cos * scale.y()
        );
    }

    public static Matrix2F64 fromColumns(Vec2F64 column0, Vec2F64 column1) {
        return new Matrix2F64(
                column0.x(), column1.x(),
                column0.y(), column1.y()
        );
    }

    public static Matrix2F64 fromRotation(AngleF64 rotation) {
        return Matrix2F64.of(rotation, Vec2F64.ONE);
    }

    public static Matrix2F64 fromScale(Vec2F64 scale) {
        return new Matrix2F64(
                scale.x(), 0d,
                0d, scale.y()
        );
    }

    public Vec2F64 column0() {
        return new Vec2F64(m00, m10);
    }

    public Vec2F64 column1() {
        return new Vec2F64(m01, m11);
    }

    public static final value class Ops implements FloatingMatrix2Ops<Matrix2F64, Vec2F64, AngleF64, Double> {

        private Ops() {}

        @Override
        @AliasExclude
        public Matrix2F64 of(Double m00, Double m01, Double m10, Double m11) {
            return new Matrix2F64(
                    m00, m01,
                    m10, m11
            );
        }

        @Override
        @AliasExclude
        public Matrix2F64 of(AngleF64 rotation, Vec2F64 scale) {
            return Matrix2F64.of(rotation, scale);
        }

        @Override
        @AliasExclude
        public Matrix2F64 fromColumns(Vec2F64 column0, Vec2F64 column1) {
            return Matrix2F64.fromColumns(column0, column1);
        }

        @Override
        @AliasExclude
        public Matrix2F64 fromRotation(AngleF64 rotation) {
            return Matrix2F64.fromRotation(rotation);
        }

        @Override
        @AliasExclude
        public Matrix2F64 fromScale(Vec2F64 scale) {
            return Matrix2F64.fromScale(scale);
        }

        @Override
        @AliasExclude
        public Matrix2F64 identity() {
            return IDENTITY;
        }

        @Override
        @AliasExclude
        public Matrix2F64 zero() {
            return ZERO;
        }

        @Override
        @AliasExclude
        public Matrix2F64 one() {
            return ONE;
        }

        @Override
        public Vec2F64 column0(Matrix2F64 matrix) {
            return matrix.column0();
        }

        @Override
        public Vec2F64 column1(Matrix2F64 matrix) {
            return matrix.column1();
        }

        @Override
        public Matrix2F64 transpose(Matrix2F64 matrix) {
            return new Matrix2F64(
                    matrix.m00, matrix.m10,
                    matrix.m01, matrix.m11
            );
        }

        @Override
        public Double determinant(Matrix2F64 matrix) {
            return fma(matrix.m00, matrix.m11, -(matrix.m01 * matrix.m10));
        }

        @Override
        public Matrix2F64 inverse(Matrix2F64 matrix) throws ArithmeticException {

            final double det = determinant(matrix);
            if (det == 0d) throw new ArithmeticException("The matrix cannot be inverted since singular.");

            return multiply(new Matrix2F64(
                    matrix.m11, -matrix.m01,
                   -matrix.m10,  matrix.m00
            ), 1d / det);
        }

        @Override
        public Matrix2F64 normalMatrix(Matrix2F64 matrix) throws ArithmeticException {
            return transpose(inverse(matrix));
        }

        @Override
        public boolean isSingular(Matrix2F64 matrix) {
            return determinant(matrix) == 0d;
        }

        @Override
        public Matrix2F64 add(Matrix2F64 matrix1, Matrix2F64 matrix2) {
            return new Matrix2F64(
                    matrix1.m00 + matrix2.m00,
                    matrix1.m01 + matrix2.m01,
                    matrix1.m10 + matrix2.m10,
                    matrix1.m11 + matrix2.m11
            );
        }

        @Override
        public Matrix2F64 subtract(Matrix2F64 matrix1, Matrix2F64 matrix2) {
            return new Matrix2F64(
                    matrix1.m00 - matrix2.m00,
                    matrix1.m01 - matrix2.m01,
                    matrix1.m10 - matrix2.m10,
                    matrix1.m11 - matrix2.m11
            );
        }

        @Override
        public Matrix2F64 multiply(Matrix2F64 matrix, Double scalar) {
            return new Matrix2F64(
                    matrix.m00 * scalar,
                    matrix.m01 * scalar,
                    matrix.m10 * scalar,
                    matrix.m11 * scalar
            );
        }

        @Override
        public Vec2F64 multiply(Matrix2F64 matrix, Vec2F64 vector) {
            return new Vec2F64(
                    fma(matrix.m00, vector.x(), matrix.m01 * vector.y()),
                    fma(matrix.m10, vector.x(), matrix.m11 * vector.y())
            );
        }

        @Override
        public Matrix2F64 multiply(Matrix2F64 matrix1, Matrix2F64 matrix2) {
            return new Matrix2F64(
                    fma(matrix1.m00, matrix2.m00, matrix1.m01 * matrix2.m10),
                    fma(matrix1.m00, matrix2.m01, matrix1.m01 * matrix2.m11),
                    fma(matrix1.m10, matrix2.m00, matrix1.m11 * matrix2.m10),
                    fma(matrix1.m10, matrix2.m01, matrix1.m11 * matrix2.m11)
            );
        }

        @Override
        public Matrix2F64 divide(Matrix2F64 matrix1, Matrix2F64 matrix2) throws ArithmeticException {
            return multiply(matrix1, inverse(matrix2));
        }

        @Override
        public Matrix2F64 remainder(Matrix2F64 matrix1, Matrix2F64 matrix2) {
            return new Matrix2F64(
                    matrix1.m00 % matrix2.m00,
                    matrix1.m01 % matrix2.m01,
                    matrix1.m10 % matrix2.m10,
                    matrix1.m11 % matrix2.m11
            );
        }

        @Override
        public Matrix2F64 negated(Matrix2F64 matrix) {
            return new Matrix2F64(
                    -matrix.m00,
                    -matrix.m01,
                    -matrix.m10,
                    -matrix.m11
            );
        }

        @Override
        @AliasExclude
        public VectorOps<Vec2F64, Double> vectorOps() {
            return Vec2F64.OPS;
        }
    }
}
