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

import org.lidiuma.math.api.matrix.Affine3;
import org.lidiuma.math.api.traits.matrix.FloatingAffine3Ops;
import org.lidiuma.math.api.traits.vector.VectorOps;
import org.lidiuma.math.processor.AliasExclude;
import org.lidiuma.math.processor.FieldAlias;
import org.lidiuma.math.rotation.QuaternionF64;
import org.lidiuma.math.vector.Vec3F64;
import static java.lang.Math.fma;
import static org.lidiuma.math.internal.AnnotationConst.MATRIX_OUT;

public value record Affine3F64(
        Matrix3F64 matrix3,
        Vec3F64 translation
) implements Affine3<Double> {

    @FieldAlias(outputClass = MATRIX_OUT)
    public static final Ops OPS = new Ops();
    public static int BYTES = Matrix3F64.BYTES + Vec3F64.BYTES;
    public static final Affine3F64 ZERO = new Affine3F64(
            0d, 0d, 0d, 0d,
            0d, 0d, 0d, 0d,
            0d, 0d, 0d, 0d
    );
    public static final Affine3F64 ONE = new Affine3F64(
            1d, 1d, 1d, 1d,
            1d, 1d, 1d, 1d,
            1d, 1d, 1d, 1d
    );
    public static final Affine3F64 IDENTITY = new Affine3F64(Matrix3F64.IDENTITY, Vec3F64.ZERO);

    /// A constructor creating a specialized affine-matrix from a generic affine-matrix.
    // This method can be a performance sink if used inappropriately.
    public Affine3F64(Affine3<Double> affine3) {
        this(
                affine3.m00(), affine3.m01(), affine3.m02(), affine3.m03(),
                affine3.m10(), affine3.m11(), affine3.m12(), affine3.m13(),
                affine3.m20(), affine3.m21(), affine3.m22(), affine3.m23()
        );
    }

    public Affine3F64(double m00, double m01, double m02, double m03,
                      double m10, double m11, double m12, double m13,
                      double m20, double m21, double m22, double m23) {
        this(new Matrix3F64(
                m00, m01, m02,
                m10, m11, m12,
                m20, m21, m22
        ), new Vec3F64(m03, m13, m23));
    }

    public static Affine3F64 of(Vec3F64 translation, QuaternionF64 rotation, Vec3F64 scale) {
        return new Affine3F64(Matrix3F64.of(rotation, scale), translation);
    }

    public static Affine3F64 of(Vec3F64 translation, Vec3F64 scale) {
        return new Affine3F64(Matrix3F64.fromScale(scale), translation);
    }

    public static Affine3F64 of(QuaternionF64 rotation, Vec3F64 scale) {
        return new Affine3F64(Matrix3F64.of(rotation, scale), Vec3F64.ZERO);
    }

    public static Affine3F64 fromColumns(Vec3F64 column0, Vec3F64 column1, Vec3F64 column2, Vec3F64 column3) {
        return new Affine3F64(Matrix3F64.fromColumns(column0, column1, column2), column3);
    }

    public static Affine3F64 fromTranslation(Vec3F64 translation) {
        return new Affine3F64(Matrix3F64.IDENTITY, translation);
    }

    public static Affine3F64 fromRotation(QuaternionF64 rotation) {
        return new Affine3F64(Matrix3F64.fromRotation(rotation), Vec3F64.ZERO);
    }

    public static Affine3F64 fromScale(Vec3F64 scale) {
        return new Affine3F64(Matrix3F64.fromScale(scale), Vec3F64.ZERO);
    }

    @Override
    public Double m00() {
        return matrix3.m00();
    }

    @Override
    public Double m01() {
        return matrix3.m01();
    }

    @Override
    public Double m02() {
        return matrix3.m02();
    }

    @Override
    public Double m03() {
        return translation.x();
    }

    @Override
    public Double m10() {
        return matrix3.m10();
    }

    @Override
    public Double m11() {
        return matrix3.m11();
    }

    @Override
    public Double m12() {
        return matrix3.m12();
    }

    @Override
    public Double m13() {
        return translation.y();
    }

    @Override
    public Double m20() {
        return matrix3.m20();
    }

    @Override
    public Double m21() {
        return matrix3.m21();
    }

    @Override
    public Double m22() {
        return matrix3.m22();
    }

    @Override
    public Double m23() {
        return translation.z();
    }

    @Override
    public Double m30() {
        return 0d;
    }

    @Override
    public Double m31() {
        return 0d;
    }

    @Override
    public Double m32() {
        return 0d;
    }

    @Override
    public Double m33() {
        return 1d;
    }

    public Vec3F64 column0() {
        return matrix3.column0();
    }

    public Vec3F64 column1() {
        return matrix3.column1();
    }

    public Vec3F64 column2() {
        return matrix3.column2();
    }

    public Vec3F64 column3() {
        return translation;
    }

    public static final value class Ops implements FloatingAffine3Ops<Affine3F64, Matrix3F64, Vec3F64, QuaternionF64, Double> {

        @Override
        @AliasExclude
        public Affine3F64 of(Double m00, Double m01, Double m02, Double m03,
                             Double m10, Double m11, Double m12, Double m13,
                             Double m20, Double m21, Double m22, Double m23) {
            return new Affine3F64(
                    m00, m01, m02, m03,
                    m10, m11, m12, m13,
                    m20, m21, m22, m23
            );
        }

        @Override
        @AliasExclude
        public Affine3F64 of(Matrix3F64 matrix3, Vec3F64 translation) {
            return new Affine3F64(matrix3, translation);
        }

        @Override
        @AliasExclude
        public Affine3F64 of(Vec3F64 translation, QuaternionF64 rotation, Vec3F64 scale) {
            return Affine3F64.of(translation, rotation, scale);
        }

        @Override
        @AliasExclude
        public Affine3F64 of(Vec3F64 translation, Vec3F64 scale) {
            return Affine3F64.of(translation, scale);
        }

        @Override
        @AliasExclude
        public Affine3F64 of(QuaternionF64 rotation, Vec3F64 scale) {
            return Affine3F64.of(rotation, scale);
        }

        @Override
        @AliasExclude
        public Affine3F64 fromColumns(Vec3F64 column0, Vec3F64 column1, Vec3F64 column2, Vec3F64 column3) {
            return Affine3F64.fromColumns(column0, column1, column2, column3);
        }

        @Override
        @AliasExclude
        public Affine3F64 fromTranslation(Vec3F64 translation) {
            return Affine3F64.fromTranslation(translation);
        }

        @Override
        @AliasExclude
        public Affine3F64 fromRotation(QuaternionF64 rotation) {
            return Affine3F64.fromRotation(rotation);
        }

        @Override
        @AliasExclude
        public Affine3F64 fromScale(Vec3F64 scale) {
            return Affine3F64.fromScale(scale);
        }

        @Override
        @AliasExclude
        public Affine3F64 identity() {
            return IDENTITY;
        }

        @Override
        @AliasExclude
        public Affine3F64 zero() {
            return ZERO;
        }

        @Override
        @AliasExclude
        public Affine3F64 one() {
            return ONE;
        }

        @Override
        public Matrix3F64 matrix3(Affine3F64 affine) {
            return affine.matrix3;
        }

        @Override
        public Vec3F64 translation(Affine3F64 affine) {
            return affine.translation;
        }

        @Override
        public Vec3F64 column0(Affine3F64 affine) {
            return affine.column0();
        }

        @Override
        public Vec3F64 column1(Affine3F64 affine) {
            return affine.column1();
        }

        @Override
        public Vec3F64 column2(Affine3F64 affine) {
            return affine.column2();
        }

        @Override
        public Vec3F64 column3(Affine3F64 affine) {
            return affine.column3();
        }

        @Override
        public Affine3F64 transpose(Affine3F64 affine) {
            return new Affine3F64(Matrix3F64.OPS.transpose(affine.matrix3), affine.translation);
        }

        @Override
        public Double determinant(Affine3F64 affine) {
            return Matrix3F64.OPS.determinant(affine.matrix3);
        }

        @Override
        public Affine3F64 inverse(Affine3F64 affine) throws ArithmeticException {
            final var mat3 = Matrix3F64.OPS.inverse(affine.matrix3);
            return new Affine3F64(mat3, Vec3F64.OPS.negated(Matrix3F64.OPS.multiply(mat3, affine.translation)));
        }

        @Override
        public Affine3F64 normalMatrix(Affine3F64 affine) throws ArithmeticException {
            return new Affine3F64(Matrix3F64.OPS.normalMatrix(affine.matrix3), Vec3F64.ZERO);
        }

        @Override
        public boolean isSingular(Affine3F64 affine) {
            return Matrix3F64.OPS.isSingular(affine.matrix3);
        }

        @Override
        public Affine3F64 add(Affine3F64 affine1, Affine3F64 affine2) {
            return new Affine3F64(
                    Matrix3F64.OPS.add(affine1.matrix3, affine2.matrix3),
                    Vec3F64.OPS.add(affine1.translation, affine2.translation)
            );
        }

        @Override
        public Affine3F64 subtract(Affine3F64 affine1, Affine3F64 affine2) {
            return new Affine3F64(
                    Matrix3F64.OPS.subtract(affine1.matrix3, affine2.matrix3),
                    Vec3F64.OPS.subtract(affine1.translation, affine2.translation)
            );
        }

        @Override
        public Affine3F64 multiply(Affine3F64 affine, Double scalar) {
            return new Affine3F64(
                    Matrix3F64.OPS.multiply(affine.matrix3, scalar),
                    Vec3F64.OPS.multiply(affine.translation, scalar)
            );
        }

        @Override
        public Vec3F64 multiply(Affine3F64 affine, Vec3F64 vector) {
            // Same as mat3 * vec3 + translation, but doing it this way I also get slightly more numerical precision.
            return new Vec3F64(
                    fma(affine.matrix3.m00(), vector.x(), fma(affine.matrix3.m01(), vector.y(), fma(affine.matrix3.m02(), vector.z(), affine.translation.x()))),
                    fma(affine.matrix3.m10(), vector.x(), fma(affine.matrix3.m11(), vector.y(), fma(affine.matrix3.m12(), vector.z(), affine.translation.y()))),
                    fma(affine.matrix3.m20(), vector.x(), fma(affine.matrix3.m21(), vector.y(), fma(affine.matrix3.m22(), vector.z(), affine.translation.z())))
            );
        }

        @Override
        public Affine3F64 multiply(Affine3F64 affine1, Affine3F64 affine2) {
            return new Affine3F64(
                    Matrix3F64.OPS.multiply(affine1.matrix3, affine2.matrix3),
                    multiply(affine1, affine2.translation)
            );
        }

        @Override
        public Affine3F64 divide(Affine3F64 affine1, Affine3F64 affine2) throws ArithmeticException {
            return multiply(affine1, inverse(affine2));
        }

        @Override
        public Affine3F64 remainder(Affine3F64 affine1, Affine3F64 affine2) {
            return new Affine3F64(
                    Matrix3F64.OPS.remainder(affine1.matrix3, affine2.matrix3),
                    Vec3F64.OPS.remainder(affine1.translation, affine2.translation)
            );
        }

        @Override
        public Affine3F64 negated(Affine3F64 affine) {
            return new Affine3F64(
                    Matrix3F64.OPS.negated(affine.matrix3),
                    Vec3F64.OPS.negated(affine.translation)
            );
        }

        @Override
        public VectorOps<Vec3F64, Double> vectorOps() {
            return Vec3F64.OPS;
        }
    }
}
