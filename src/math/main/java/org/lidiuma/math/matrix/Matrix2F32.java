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
import org.lidiuma.math.rotation.AngleF32;
import org.lidiuma.math.vector.Vec2F32;
import static java.lang.Math.fma;
import static org.lidiuma.math.internal.AnnotationConst.MATRIX_OUT;

public value record Matrix2F32(
        @Override Float m00, @Override Float m01,
        @Override Float m10, @Override Float m11
) implements Matrix2<Float> {

    @FieldAlias(outputClass = MATRIX_OUT)
    public static final Ops OPS = new Ops();
    public static final int BYTES = Float.BYTES * 4;
    public static final Matrix2F32 ZERO = new Matrix2F32(
            0f, 0f,
            0f, 0f
    );
    public static final Matrix2F32 ONE = new Matrix2F32(
            1f, 1f,
            1f, 1f
    );
    public static final Matrix2F32 IDENTITY = new Matrix2F32(
            1f, 0f,
            0f, 1f
    );

    /// A constructor creating a specialized matrix from a generic matrix.
    // This method can be a performance sink if used inappropriately.
    public Matrix2F32(Matrix2<Float> matrix2) {
        this(
                matrix2.m00(), matrix2.m01(),
                matrix2.m10(), matrix2.m11()
        );
    }

    public static Matrix2F32 of(AngleF32 rotation, Vec2F32 scale) {
        final float cos = AngleF32.OPS.cos(rotation);
        final float sin = AngleF32.OPS.sin(rotation);
        return new Matrix2F32(
                cos * scale.x(), -sin * scale.y(),
                sin * scale.x(),  cos * scale.y()
        );
    }

    public static Matrix2F32 fromColumns(Vec2F32 column0, Vec2F32 column1) {
        return new Matrix2F32(
                column0.x(), column1.x(),
                column0.y(), column1.y()
        );
    }

    public static Matrix2F32 fromRotation(AngleF32 rotation) {
        return Matrix2F32.of(rotation, Vec2F32.ONE);
    }

    public static Matrix2F32 fromScale(Vec2F32 scale) {
        return new Matrix2F32(
                scale.x(), 0f,
                0f, scale.y()
        );
    }

    public Vec2F32 column0() {
        return new Vec2F32(m00, m10);
    }

    public Vec2F32 column1() {
        return new Vec2F32(m01, m11);
    }

    public static final value class Ops implements FloatingMatrix2Ops<Matrix2F32, Vec2F32, AngleF32, Float> {

        private Ops() {}

        @Override
        @AliasExclude
        public Matrix2F32 of(Float m00, Float m01, Float m10, Float m11) {
            return new Matrix2F32(
                    m00, m01,
                    m10, m11
            );
        }

        @Override
        @AliasExclude
        public Matrix2F32 of(AngleF32 rotation, Vec2F32 scale) {
            return Matrix2F32.of(rotation, scale);
        }

        @Override
        @AliasExclude
        public Matrix2F32 fromColumns(Vec2F32 column0, Vec2F32 column1) {
            return Matrix2F32.fromColumns(column0, column1);
        }

        @Override
        @AliasExclude
        public Matrix2F32 fromRotation(AngleF32 rotation) {
            return Matrix2F32.fromRotation(rotation);
        }

        @Override
        @AliasExclude
        public Matrix2F32 fromScale(Vec2F32 scale) {
            return Matrix2F32.fromScale(scale);
        }

        @Override
        @AliasExclude
        public Matrix2F32 identity() {
            return IDENTITY;
        }

        @Override
        @AliasExclude
        public Matrix2F32 zero() {
            return ZERO;
        }

        @Override
        @AliasExclude
        public Matrix2F32 one() {
            return ONE;
        }

        @Override
        public Vec2F32 column0(Matrix2F32 matrix) {
            return matrix.column0();
        }

        @Override
        public Vec2F32 column1(Matrix2F32 matrix) {
            return matrix.column1();
        }

        @Override
        public Matrix2F32 transpose(Matrix2F32 matrix) {
            return new Matrix2F32(
                    matrix.m00, matrix.m10,
                    matrix.m01, matrix.m11
            );
        }

        @Override
        public Float determinant(Matrix2F32 matrix) {
            return fma(matrix.m00, matrix.m11, -(matrix.m01 * matrix.m10));
        }

        @Override
        public Matrix2F32 inverse(Matrix2F32 matrix) throws ArithmeticException {

            final float det = determinant(matrix);
            if (det == 0f) throw new ArithmeticException("The matrix cannot be inverted since singular.");

            return multiply(new Matrix2F32(
                    matrix.m11, -matrix.m01,
                   -matrix.m10,  matrix.m00
            ), 1f / det);
        }

        @Override
        public Matrix2F32 normalMatrix(Matrix2F32 matrix) throws ArithmeticException {
            return transpose(inverse(matrix));
        }

        @Override
        public boolean isSingular(Matrix2F32 matrix) {
            return determinant(matrix) == 0f;
        }

        @Override
        public Matrix2F32 add(Matrix2F32 matrix1, Matrix2F32 matrix2) {
            return new Matrix2F32(
                    matrix1.m00 + matrix2.m00,
                    matrix1.m01 + matrix2.m01,
                    matrix1.m10 + matrix2.m10,
                    matrix1.m11 + matrix2.m11
            );
        }

        @Override
        public Matrix2F32 subtract(Matrix2F32 matrix1, Matrix2F32 matrix2) {
            return new Matrix2F32(
                    matrix1.m00 - matrix2.m00,
                    matrix1.m01 - matrix2.m01,
                    matrix1.m10 - matrix2.m10,
                    matrix1.m11 - matrix2.m11
            );
        }

        @Override
        public Matrix2F32 multiply(Matrix2F32 matrix, Float scalar) {
            return new Matrix2F32(
                    matrix.m00 * scalar,
                    matrix.m01 * scalar,
                    matrix.m10 * scalar,
                    matrix.m11 * scalar
            );
        }

        @Override
        public Vec2F32 multiply(Matrix2F32 matrix, Vec2F32 vector) {
            return new Vec2F32(
                    fma(matrix.m00, vector.x(), matrix.m01 * vector.y()),
                    fma(matrix.m10, vector.x(), matrix.m11 * vector.y())
            );
        }

        @Override
        public Matrix2F32 multiply(Matrix2F32 matrix1, Matrix2F32 matrix2) {
            return new Matrix2F32(
                    fma(matrix1.m00, matrix2.m00, matrix1.m01 * matrix2.m10),
                    fma(matrix1.m00, matrix2.m01, matrix1.m01 * matrix2.m11),
                    fma(matrix1.m10, matrix2.m00, matrix1.m11 * matrix2.m10),
                    fma(matrix1.m10, matrix2.m01, matrix1.m11 * matrix2.m11)
            );
        }

        @Override
        public Matrix2F32 divide(Matrix2F32 matrix1, Matrix2F32 matrix2) throws ArithmeticException {
            return multiply(matrix1, inverse(matrix2));
        }

        @Override
        public Matrix2F32 remainder(Matrix2F32 matrix1, Matrix2F32 matrix2) {
            return new Matrix2F32(
                    matrix1.m00 % matrix2.m00,
                    matrix1.m01 % matrix2.m01,
                    matrix1.m10 % matrix2.m10,
                    matrix1.m11 % matrix2.m11
            );
        }

        @Override
        public Matrix2F32 negated(Matrix2F32 matrix) {
            return new Matrix2F32(
                    -matrix.m00,
                    -matrix.m01,
                    -matrix.m10,
                    -matrix.m11
            );
        }

        @Override
        @AliasExclude
        public VectorOps<Vec2F32, Float> vectorOps() {
            return Vec2F32.OPS;
        }
    }
}
