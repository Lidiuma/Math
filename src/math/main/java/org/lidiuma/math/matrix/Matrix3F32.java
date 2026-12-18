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
import org.lidiuma.math.api.traits.matrix.Matrix3Ops;
import org.lidiuma.math.processor.AliasExclude;
import org.lidiuma.math.processor.FactoryAlias;
import org.lidiuma.math.processor.FieldAlias;
import org.lidiuma.math.processor.NamedAlias;
import org.lidiuma.math.vector.Vec3F32;
import static java.lang.Math.fma;
import static org.lidiuma.math.internal.AnnotationConst.*;

@FactoryAlias(methodName = MATRIX3_FACTORY, outputClass = MATRIX_OUT)
public value record Matrix3F32(
        // I'm not using an array because it's an identity object, and this reads and feels better to work with.
        @Override Float m00, @Override Float m01, @Override Float m02,
        @Override Float m10, @Override Float m11, @Override Float m12,
        @Override Float m20, @Override Float m21, @Override Float m22
) implements Matrix3<Float> {

    @FieldAlias(outputClass = MATRIX_OUT)
    public static final Ops OPS = new Ops();

    /// A constructor creating a specialized matrix from a generic matrix.
    @AliasExclude // This method can be a performance sink if used inappropriately, so I exclude it from the alias.
    public Matrix3F32(Matrix3<Float> matrix3) {
        this(
                matrix3.m00(), matrix3.m01(), matrix3.m02(),
                matrix3.m10(), matrix3.m11(), matrix3.m12(),
                matrix3.m20(), matrix3.m21(), matrix3.m22()
        );
    }

    public static final value class Ops implements Matrix3Ops<Matrix3F32, Vec3F32, Float> {

        private Ops() {}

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
        @NamedAlias(methodName = ZERO_FACTORY + UPPER_MATRIX3_FACTORY + F32)
        public Matrix3F32 zero() {
            return new Matrix3F32(
                    0f, 0f, 0f,
                    0f, 0f, 0f,
                    0f, 0f, 0f
            );
        }

        @Override
        @NamedAlias(methodName = ONE_FACTORY + UPPER_MATRIX3_FACTORY + F32)
        public Matrix3F32 one() {
            return new Matrix3F32(
                    1f, 1f, 1f,
                    1f, 1f, 1f,
                    1f, 1f, 1f
            );
        }

        @Override
        @NamedAlias(methodName = IDENTITY_FACTORY + UPPER_MATRIX3_FACTORY + F32)
        public Matrix3F32 identity() {
            return new Matrix3F32(
                    1f, 0f, 0f,
                    0f, 1f, 0f,
                    0f, 0f, 1f
            );
        }

        @Override
        @AliasExclude
        public Vec3F32.Ops vectorOps() {
            return Vec3F32.OPS;
        }

        @Override
        public Matrix3F32 transpose(Matrix3F32 affine) {
            return new Matrix3F32(
                    affine.m00(), affine.m10(), affine.m20(),
                    affine.m01(), affine.m11(), affine.m21(),
                    affine.m02(), affine.m12(), affine.m22()
            );
        }

        @Override
        public Float determinant(Matrix3F32 matrix) {
            return fma(matrix.m00(), fma(matrix.m11(), matrix.m22(), -matrix.m12() * matrix.m21()),
                    fma(-matrix.m01(), fma(matrix.m10(), matrix.m22(), -matrix.m12() * matrix.m20()),
                            (matrix.m02()* fma(matrix.m10(), matrix.m21(), -matrix.m11() * matrix.m20()))));
        }

        @Override
        public Matrix3F32 inverse(Matrix3F32 matrix) throws ArithmeticException {

            final float det = determinant(matrix);
            if (det == 0f) throw new ArithmeticException("The matrix cannot be inverted since singular.");

            final float inv = 1f / det;
            final float m00 = fma(matrix.m11(), matrix.m22(), -matrix.m12() * matrix.m21()) * inv;
            final float m01 = fma(matrix.m02(), matrix.m21(), -matrix.m01() * matrix.m22()) * inv;
            final float m02 = fma(matrix.m01(), matrix.m12(), -matrix.m02() * matrix.m11()) * inv;

            final float m10 = fma(matrix.m12(), matrix.m20(), -matrix.m10() * matrix.m22()) * inv;
            final float m11 = fma(matrix.m00(), matrix.m22(), -matrix.m02() * matrix.m20()) * inv;
            final float m12 = fma(matrix.m02(), matrix.m10(), -matrix.m00() * matrix.m12()) * inv;

            final float m20 = fma(matrix.m10(), matrix.m21(), -matrix.m11() * matrix.m20()) * inv;
            final float m21 = fma(matrix.m01(), matrix.m20(), -matrix.m00() * matrix.m21()) * inv;
            final float m22 = fma(matrix.m00(), matrix.m11(), -matrix.m01() * matrix.m10()) * inv;

            return new Matrix3F32(
                    m00, m01, m02,
                    m10, m11, m12,
                    m20, m21, m22
            );
        }

        @Override
        public Vec3F32 multiply(Matrix3F32 matrix, Vec3F32 vector) {
            return new Vec3F32(
                    fma(matrix.m00(), vector.x(), fma(matrix.m01(), vector.y(), matrix.m02() * vector.z())),
                    fma(matrix.m10(), vector.x(), fma(matrix.m11(), vector.y(), matrix.m12() * vector.z())),
                    fma(matrix.m20(), vector.x(), fma(matrix.m21(), vector.y(), matrix.m22() * vector.z()))
            );
        }

        @Override
        public Matrix3F32 multiply(Matrix3F32 matrix, Float scalar) {
            return new Matrix3F32(
                    matrix.m00() * scalar,
                    matrix.m01() * scalar,
                    matrix.m02() * scalar,
                    matrix.m10() * scalar,
                    matrix.m11() * scalar,
                    matrix.m12() * scalar,
                    matrix.m20() * scalar,
                    matrix.m21() * scalar,
                    matrix.m22() * scalar
            );
        }

        @Override
        public Matrix3F32 add(Matrix3F32 op1, Matrix3F32 op2) {
            return new Matrix3F32(
                    op1.m00() + op2.m00(),
                    op1.m01() + op2.m01(),
                    op1.m02() + op2.m02(),
                    op1.m10() + op2.m10(),
                    op1.m11() + op2.m11(),
                    op1.m12() + op2.m12(),
                    op1.m20() + op2.m20(),
                    op1.m21() + op2.m21(),
                    op1.m22() + op2.m22()
            );
        }

        @Override
        public Matrix3F32 subtract(Matrix3F32 op1, Matrix3F32 op2) {
            return new Matrix3F32(
                    op1.m00() - op2.m00(),
                    op1.m01() - op2.m01(),
                    op1.m02() - op2.m02(),
                    op1.m10() - op2.m10(),
                    op1.m11() - op2.m11(),
                    op1.m12() - op2.m12(),
                    op1.m20() - op2.m20(),
                    op1.m21() - op2.m21(),
                    op1.m22() - op2.m22()
            );
        }

        private Matrix3F32 columns(Vec3F32 column0, Vec3F32 column1, Vec3F32 column2) {
            return new Matrix3F32(
                    column0.x(), column1.x(), column2.x(),
                    column0.y(), column1.y(), column2.y(),
                    column0.z(), column1.z(), column2.z()
            );
        }

        private Vec3F32 mulCol0(Matrix3F32 op1, float op2M00, float op2M10, float op2M20) {
            return new Vec3F32(
                    fma(op1.m00, op2M00, fma(op1.m01, op2M10, op1.m02 * op2M20)),
                    fma(op1.m10, op2M00, fma(op1.m11, op2M10, op1.m12 * op2M20)),
                    fma(op1.m20, op2M00, fma(op1.m21, op2M10, op1.m22 * op2M20))
            );
        }

        private Vec3F32 mulCol1(Matrix3F32 op1, float op2M01, float op2M11, float op2M21) {
            return new Vec3F32(
                    fma(op1.m00, op2M01, fma(op1.m01, op2M11, op1.m02 * op2M21)),
                    fma(op1.m10, op2M01, fma(op1.m11, op2M11, op1.m12 * op2M21)),
                    fma(op1.m20, op2M01, fma(op1.m21, op2M11, op1.m22 * op2M21))
            );
        }

        private Vec3F32 mulCol2(Matrix3F32 op1, float op2M02, float op2M12, float op2M22) {
            return new Vec3F32(
                    fma(op1.m00, op2M02, fma(op1.m01, op2M12, op1.m02 * op2M22)),
                    fma(op1.m10, op2M02, fma(op1.m11, op2M12, op1.m12 * op2M22)),
                    fma(op1.m20, op2M02, fma(op1.m21, op2M12, op1.m22 * op2M22))
            );
        }

        @Override
        public Matrix3F32 multiply(Matrix3F32 op1, Matrix3F32 op2) {
            return columns(
                    mulCol0(op1, op2.m00, op2.m10, op2.m20),
                    mulCol1(op1, op2.m01, op2.m11, op2.m21),
                    mulCol2(op1, op2.m02, op2.m12, op2.m22)
            );
        }

        @Override
        public Matrix3F32 remainder(Matrix3F32 op1, Matrix3F32 op2) {
            return new Matrix3F32(
                    op1.m00() % op2.m00(),
                    op1.m01() % op2.m01(),
                    op1.m02() % op2.m02(),
                    op1.m10() % op2.m10(),
                    op1.m11() % op2.m11(),
                    op1.m12() % op2.m12(),
                    op1.m20() % op2.m20(),
                    op1.m21() % op2.m21(),
                    op1.m22() % op2.m22()
            );
        }

        @Override
        public Matrix3F32 negated(Matrix3F32 operand) {
            return new Matrix3F32(
                    -operand.m00(), -operand.m01(), -operand.m02(),
                    -operand.m10(), -operand.m11(), -operand.m12(),
                    -operand.m20(), -operand.m21(), -operand.m22()
            );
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
        public Matrix3F32 divide(Matrix3F32 op1, Matrix3F32 op2) throws ArithmeticException {
            return multiply(op1, inverse(op2));
        }
    }
}
