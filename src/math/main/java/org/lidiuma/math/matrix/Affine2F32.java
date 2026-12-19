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

import org.lidiuma.math.api.matrix.Affine2;
import org.lidiuma.math.api.traits.matrix.FloatingAffine2Ops;
import org.lidiuma.math.api.traits.vector.VectorOps;
import org.lidiuma.math.processor.AliasExclude;
import org.lidiuma.math.processor.FieldAlias;
import org.lidiuma.math.rotation.AngleF32;
import org.lidiuma.math.vector.Vec2F32;
import static java.lang.Math.fma;
import static org.lidiuma.math.internal.AnnotationConst.MATRIX_OUT;

public value record Affine2F32(Matrix2F32 matrix2, Vec2F32 translation) implements Affine2<Float> {

    @FieldAlias(outputClass = MATRIX_OUT)
    public static final Ops OPS = new Ops();
    public static final int BYTES = Matrix2F32.BYTES + Vec2F32.BYTES;
    public static final Affine2F32 ZERO = new Affine2F32(Matrix2F32.ZERO, Vec2F32.ZERO);
    public static final Affine2F32 ONE = new Affine2F32(Matrix2F32.ONE, Vec2F32.ONE);
    public static final Affine2F32 IDENTITY = new Affine2F32(Matrix2F32.IDENTITY, Vec2F32.ZERO);

    /// A constructor creating a specialized affine-matrix from a generic affine-matrix.
    // This method can be a performance sink if used inappropriately.
    public Affine2F32(Affine2<Float> affine2) {
        this(
                affine2.m00(), affine2.m01(), affine2.m02(),
                affine2.m10(), affine2.m11(), affine2.m12()
        );
    }

    public Affine2F32(float m00, float m01, float m02,
                      float m10, float m11, float m12) {
        this(new Matrix2F32(
                m00, m01,
                m10, m11
        ), new Vec2F32(m02, m12));
    }

    public static Affine2F32 of(Vec2F32 translation, AngleF32 rotation, Vec2F32 scale) {
        return new Affine2F32(Matrix2F32.of(rotation, scale), translation);
    }

    public static Affine2F32 of(AngleF32 rotation, Vec2F32 scale) {
        return new Affine2F32(Matrix2F32.of(rotation, scale), Vec2F32.ZERO);
    }

    public static Affine2F32 fromColumns(Vec2F32 column0, Vec2F32 column1, Vec2F32 column2) {
        return new Affine2F32(Matrix2F32.fromColumns(column0, column1), column2);
    }

    public static Affine2F32 fromTranslation(Vec2F32 translation) {
        return new Affine2F32(Matrix2F32.IDENTITY, translation);
    }

    public static Affine2F32 fromRotation(AngleF32 rotation) {
        return new Affine2F32(Matrix2F32.fromRotation(rotation), Vec2F32.ZERO);
    }

    public static Affine2F32 fromScale(Vec2F32 scale) {
        return new Affine2F32(Matrix2F32.fromScale(scale), Vec2F32.ZERO);
    }

    @Override
    public Float m00() {
        return matrix2.m00();
    }

    @Override
    public Float m01() {
        return matrix2.m01();
    }

    @Override
    public Float m02() {
        return translation.x();
    }

    @Override
    public Float m10() {
        return matrix2.m10();
    }

    @Override
    public Float m11() {
        return matrix2.m11();
    }

    @Override
    public Float m12() {
        return translation.y();
    }

    @Override
    public Float m20() {
        return 0f;
    }

    @Override
    public Float m21() {
        return 0f;
    }

    @Override
    public Float m22() {
        return 1f;
    }

    public Vec2F32 column0() {
        return matrix2.column0();
    }

    public Vec2F32 column1() {
        return matrix2.column1();
    }

    public Vec2F32 column2() {
        return translation;
    }

    public static final value class Ops implements FloatingAffine2Ops<Affine2F32, Matrix2F32, Vec2F32, AngleF32, Float> {

        private Ops() {}

        @Override
        @AliasExclude
        public Affine2F32 of(Float m00, Float m01, Float m02,
                             Float m10, Float m11, Float m12) {
            return new Affine2F32(
                    m00, m01, m02,
                    m10, m11, m12
            );
        }

        @Override
        @AliasExclude
        public Affine2F32 of(Matrix2F32 matrix2, Vec2F32 translation) {
            return new Affine2F32(matrix2, translation);
        }

        @Override
        @AliasExclude
        public Affine2F32 of(Vec2F32 translation, AngleF32 rotation, Vec2F32 scale) {
            return Affine2F32.of(translation, rotation, scale);
        }

        @Override
        @AliasExclude
        public Affine2F32 of(AngleF32 rotation, Vec2F32 scale) {
            return Affine2F32.of(rotation, scale);
        }

        @Override
        @AliasExclude
        public Affine2F32 fromColumns(Vec2F32 column0, Vec2F32 column1, Vec2F32 column2) {
            return Affine2F32.fromColumns(column0, column1, column2);
        }

        @Override
        @AliasExclude
        public Affine2F32 fromTranslation(Vec2F32 translation) {
            return Affine2F32.fromTranslation(translation);
        }

        @Override
        @AliasExclude
        public Affine2F32 fromRotation(AngleF32 rotation) {
            return Affine2F32.fromRotation(rotation);
        }

        @Override
        @AliasExclude
        public Affine2F32 fromScale(Vec2F32 scale) {
            return Affine2F32.fromScale(scale);
        }

        @Override
        @AliasExclude
        public Affine2F32 identity() {
            return IDENTITY;
        }

        @Override
        @AliasExclude
        public Affine2F32 zero() {
            return ZERO;
        }

        @Override
        @AliasExclude
        public Affine2F32 one() {
            return ONE;
        }

        @Override
        public Matrix2F32 matrix2(Affine2F32 affine) {
            return affine.matrix2;
        }

        @Override
        public Vec2F32 translation(Affine2F32 affine) {
            return affine.translation;
        }

        @Override
        public Vec2F32 column0(Affine2F32 affine) {
            return affine.column0();
        }

        @Override
        public Vec2F32 column1(Affine2F32 affine) {
            return affine.column1();
        }

        @Override
        public Vec2F32 column2(Affine2F32 affine) {
            return affine.column2();
        }

        @Override
        public Affine2F32 transpose(Affine2F32 affine) {
            return new Affine2F32(Matrix2F32.OPS.transpose(affine.matrix2), affine.translation);
        }

        @Override
        public Float determinant(Affine2F32 affine) {
            return Matrix2F32.OPS.determinant(affine.matrix2);
        }

        @Override
        public Affine2F32 inverse(Affine2F32 affine) throws ArithmeticException {
            final var mat2 = Matrix2F32.OPS.inverse(affine.matrix2);
            return new Affine2F32(mat2, Vec2F32.OPS.negated(Matrix2F32.OPS.multiply(mat2, affine.translation)));
        }

        @Override
        public Affine2F32 normalMatrix(Affine2F32 affine) throws ArithmeticException {
            return new Affine2F32(Matrix2F32.OPS.normalMatrix(affine.matrix2), Vec2F32.ZERO);
        }

        @Override
        public boolean isSingular(Affine2F32 affine) {
            return Matrix2F32.OPS.isSingular(affine.matrix2);
        }

        @Override
        public Affine2F32 add(Affine2F32 affine1, Affine2F32 affine2) {
            return new Affine2F32(
                    Matrix2F32.OPS.add(affine1.matrix2, affine2.matrix2),
                    Vec2F32.OPS.add(affine1.translation, affine2.translation)
            );
        }

        @Override
        public Affine2F32 subtract(Affine2F32 affine1, Affine2F32 affine2) {
            return new Affine2F32(
                    Matrix2F32.OPS.subtract(affine1.matrix2, affine2.matrix2),
                    Vec2F32.OPS.subtract(affine1.translation, affine2.translation)
            );
        }

        @Override
        public Affine2F32 multiply(Affine2F32 affine, Float scalar) {
            return new Affine2F32(
                    Matrix2F32.OPS.multiply(affine.matrix2, scalar),
                    Vec2F32.OPS.multiply(affine.translation, scalar)
            );
        }

        @Override
        public Vec2F32 multiply(Affine2F32 affine, Vec2F32 vector) {
            return new Vec2F32(
                    fma(affine.matrix2.m00(), vector.x(), fma(affine.matrix2.m01(), vector.y(), affine.translation.x())),
                    fma(affine.matrix2.m10(), vector.x(), fma(affine.matrix2.m11(), vector.y(), affine.translation.y()))
            );
        }

        @Override
        public Affine2F32 multiply(Affine2F32 affine1, Affine2F32 affine2) {
            return new Affine2F32(
                    Matrix2F32.OPS.multiply(affine1.matrix2, affine2.matrix2),
                    multiply(affine1, affine2.translation)
            );
        }

        @Override
        public Affine2F32 divide(Affine2F32 affine1, Affine2F32 affine2) throws ArithmeticException {
            return multiply(affine1, inverse(affine2));
        }

        @Override
        public Affine2F32 remainder(Affine2F32 affine1, Affine2F32 affine2) {
            return new Affine2F32(
                    Matrix2F32.OPS.remainder(affine1.matrix2, affine2.matrix2),
                    Vec2F32.OPS.remainder(affine1.translation, affine2.translation)
            );
        }

        @Override
        public Affine2F32 negated(Affine2F32 affine) {
            return new Affine2F32(
                    Matrix2F32.OPS.negated(affine.matrix2),
                    Vec2F32.OPS.negated(affine.translation)
            );
        }

        @Override
        @AliasExclude
        public VectorOps<Vec2F32, Float> vectorOps() {
            return Vec2F32.OPS;
        }
    }
}
