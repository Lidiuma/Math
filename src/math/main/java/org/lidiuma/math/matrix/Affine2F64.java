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
import org.lidiuma.math.rotation.AngleF64;
import org.lidiuma.math.vector.Vec2F64;
import static java.lang.Math.fma;
import static org.lidiuma.math.internal.AnnotationConst.MATRIX_OUT;

public value record Affine2F64(Matrix2F64 matrix2, Vec2F64 translation) implements Affine2<Double> {

    @FieldAlias(outputClass = MATRIX_OUT)
    public static final Ops OPS = new Ops();
    public static final int BYTES = Matrix2F64.BYTES + Vec2F64.BYTES;
    public static final Affine2F64 ZERO = new Affine2F64(Matrix2F64.ZERO, Vec2F64.ZERO);
    public static final Affine2F64 ONE = new Affine2F64(Matrix2F64.ONE, Vec2F64.ONE);
    public static final Affine2F64 IDENTITY = new Affine2F64(Matrix2F64.IDENTITY, Vec2F64.ZERO);

    /// A constructor creating a specialized affine-matrix from a generic affine-matrix.
    // This method can be a performance sink if used inappropriately.
    public Affine2F64(Affine2<Double> affine2) {
        this(
                affine2.m00(), affine2.m01(), affine2.m02(),
                affine2.m10(), affine2.m11(), affine2.m12()
        );
    }

    public Affine2F64(double m00, double m01, double m02,
                      double m10, double m11, double m12) {
        this(new Matrix2F64(
                m00, m01,
                m10, m11
        ), new Vec2F64(m02, m12));
    }

    public static Affine2F64 of(Vec2F64 translation, AngleF64 rotation, Vec2F64 scale) {
        return new Affine2F64(Matrix2F64.of(rotation, scale), translation);
    }

    public static Affine2F64 of(AngleF64 rotation, Vec2F64 scale) {
        return new Affine2F64(Matrix2F64.of(rotation, scale), Vec2F64.ZERO);
    }

    public static Affine2F64 fromColumns(Vec2F64 column0, Vec2F64 column1, Vec2F64 column2) {
        return new Affine2F64(Matrix2F64.fromColumns(column0, column1), column2);
    }

    public static Affine2F64 fromTranslation(Vec2F64 translation) {
        return new Affine2F64(Matrix2F64.IDENTITY, translation);
    }

    public static Affine2F64 fromRotation(AngleF64 rotation) {
        return new Affine2F64(Matrix2F64.fromRotation(rotation), Vec2F64.ZERO);
    }

    public static Affine2F64 fromScale(Vec2F64 scale) {
        return new Affine2F64(Matrix2F64.fromScale(scale), Vec2F64.ZERO);
    }

    @Override
    public Double m00() {
        return matrix2.m00();
    }

    @Override
    public Double m01() {
        return matrix2.m01();
    }

    @Override
    public Double m02() {
        return translation.x();
    }

    @Override
    public Double m10() {
        return matrix2.m10();
    }

    @Override
    public Double m11() {
        return matrix2.m11();
    }

    @Override
    public Double m12() {
        return translation.y();
    }

    @Override
    public Double m20() {
        return 0d;
    }

    @Override
    public Double m21() {
        return 0d;
    }

    @Override
    public Double m22() {
        return 1d;
    }

    public Vec2F64 column0() {
        return matrix2.column0();
    }

    public Vec2F64 column1() {
        return matrix2.column1();
    }

    public Vec2F64 column2() {
        return translation;
    }

    public static final value class Ops implements FloatingAffine2Ops<Affine2F64, Matrix2F64, Vec2F64, AngleF64, Double> {

        private Ops() {}

        @Override
        @AliasExclude
        public Affine2F64 of(Double m00, Double m01, Double m02,
                             Double m10, Double m11, Double m12) {
            return new Affine2F64(
                    m00, m01, m02,
                    m10, m11, m12
            );
        }

        @Override
        @AliasExclude
        public Affine2F64 of(Matrix2F64 matrix2, Vec2F64 translation) {
            return new Affine2F64(matrix2, translation);
        }

        @Override
        @AliasExclude
        public Affine2F64 of(Vec2F64 translation, AngleF64 rotation, Vec2F64 scale) {
            return Affine2F64.of(translation, rotation, scale);
        }

        @Override
        @AliasExclude
        public Affine2F64 of(AngleF64 rotation, Vec2F64 scale) {
            return Affine2F64.of(rotation, scale);
        }

        @Override
        @AliasExclude
        public Affine2F64 fromColumns(Vec2F64 column0, Vec2F64 column1, Vec2F64 column2) {
            return Affine2F64.fromColumns(column0, column1, column2);
        }

        @Override
        @AliasExclude
        public Affine2F64 fromTranslation(Vec2F64 translation) {
            return Affine2F64.fromTranslation(translation);
        }

        @Override
        @AliasExclude
        public Affine2F64 fromRotation(AngleF64 rotation) {
            return Affine2F64.fromRotation(rotation);
        }

        @Override
        @AliasExclude
        public Affine2F64 fromScale(Vec2F64 scale) {
            return Affine2F64.fromScale(scale);
        }

        @Override
        @AliasExclude
        public Affine2F64 identity() {
            return IDENTITY;
        }

        @Override
        @AliasExclude
        public Affine2F64 zero() {
            return ZERO;
        }

        @Override
        @AliasExclude
        public Affine2F64 one() {
            return ONE;
        }

        @Override
        public Matrix2F64 matrix2(Affine2F64 affine) {
            return affine.matrix2;
        }

        @Override
        public Vec2F64 translation(Affine2F64 affine) {
            return affine.translation;
        }

        @Override
        public Vec2F64 column0(Affine2F64 affine) {
            return affine.column0();
        }

        @Override
        public Vec2F64 column1(Affine2F64 affine) {
            return affine.column1();
        }

        @Override
        public Vec2F64 column2(Affine2F64 affine) {
            return affine.column2();
        }

        @Override
        public Affine2F64 transpose(Affine2F64 affine) {
            return new Affine2F64(Matrix2F64.OPS.transpose(affine.matrix2), affine.translation);
        }

        @Override
        public Double determinant(Affine2F64 affine) {
            return Matrix2F64.OPS.determinant(affine.matrix2);
        }

        @Override
        public Affine2F64 inverse(Affine2F64 affine) throws ArithmeticException {
            final var mat2 = Matrix2F64.OPS.inverse(affine.matrix2);
            return new Affine2F64(mat2, Vec2F64.OPS.negated(Matrix2F64.OPS.multiply(mat2, affine.translation)));
        }

        @Override
        public Affine2F64 normalMatrix(Affine2F64 affine) throws ArithmeticException {
            return new Affine2F64(Matrix2F64.OPS.normalMatrix(affine.matrix2), Vec2F64.ZERO);
        }

        @Override
        public boolean isSingular(Affine2F64 affine) {
            return Matrix2F64.OPS.isSingular(affine.matrix2);
        }

        @Override
        public Affine2F64 add(Affine2F64 affine1, Affine2F64 affine2) {
            return new Affine2F64(
                    Matrix2F64.OPS.add(affine1.matrix2, affine2.matrix2),
                    Vec2F64.OPS.add(affine1.translation, affine2.translation)
            );
        }

        @Override
        public Affine2F64 subtract(Affine2F64 affine1, Affine2F64 affine2) {
            return new Affine2F64(
                    Matrix2F64.OPS.subtract(affine1.matrix2, affine2.matrix2),
                    Vec2F64.OPS.subtract(affine1.translation, affine2.translation)
            );
        }

        @Override
        public Affine2F64 multiply(Affine2F64 affine, Double scalar) {
            return new Affine2F64(
                    Matrix2F64.OPS.multiply(affine.matrix2, scalar),
                    Vec2F64.OPS.multiply(affine.translation, scalar)
            );
        }

        @Override
        public Vec2F64 multiply(Affine2F64 affine, Vec2F64 vector) {
            return new Vec2F64(
                    fma(affine.matrix2.m00(), vector.x(), fma(affine.matrix2.m01(), vector.y(), affine.translation.x())),
                    fma(affine.matrix2.m10(), vector.x(), fma(affine.matrix2.m11(), vector.y(), affine.translation.y()))
            );
        }

        @Override
        public Affine2F64 multiply(Affine2F64 affine1, Affine2F64 affine2) {
            return new Affine2F64(
                    Matrix2F64.OPS.multiply(affine1.matrix2, affine2.matrix2),
                    multiply(affine1, affine2.translation)
            );
        }

        @Override
        public Affine2F64 divide(Affine2F64 affine1, Affine2F64 affine2) throws ArithmeticException {
            return multiply(affine1, inverse(affine2));
        }

        @Override
        public Affine2F64 remainder(Affine2F64 affine1, Affine2F64 affine2) {
            return new Affine2F64(
                    Matrix2F64.OPS.remainder(affine1.matrix2, affine2.matrix2),
                    Vec2F64.OPS.remainder(affine1.translation, affine2.translation)
            );
        }

        @Override
        public Affine2F64 negated(Affine2F64 affine) {
            return new Affine2F64(
                    Matrix2F64.OPS.negated(affine.matrix2),
                    Vec2F64.OPS.negated(affine.translation)
            );
        }

        @Override
        @AliasExclude
        public VectorOps<Vec2F64, Double> vectorOps() {
            return Vec2F64.OPS;
        }
    }
}
