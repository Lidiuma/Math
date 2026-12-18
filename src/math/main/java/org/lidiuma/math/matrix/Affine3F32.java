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
import org.lidiuma.math.rotation.QuaternionF32;
import org.lidiuma.math.vector.Vec3F32;
import static java.lang.Math.fma;
import static org.lidiuma.math.internal.AnnotationConst.MATRIX_OUT;

public value record Affine3F32(
        Matrix3F32 matrix3,
        Vec3F32 translation
) implements Affine3<Float> {

    @FieldAlias(outputClass = MATRIX_OUT)
    public static final Ops OPS = new Ops();
    public static int BYTES = Matrix3F32.BYTES + Vec3F32.BYTES;
    public static final Affine3F32 ZERO = new Affine3F32(
            0f, 0f, 0f, 0f,
            0f, 0f, 0f, 0f,
            0f, 0f, 0f, 0f
    );
    public static final Affine3F32 ONE = new Affine3F32(
            1f, 1f, 1f, 1f,
            1f, 1f, 1f, 1f,
            1f, 1f, 1f, 1f
    );
    public static final Affine3F32 IDENTITY = new Affine3F32(Matrix3F32.IDENTITY, Vec3F32.ZERO);

    /// A constructor creating a specialized affine-matrix from a generic affine-matrix.
    // This method can be a performance sink if used inappropriately.
    public Affine3F32(Affine3<Float> affine3) {
        this(
                affine3.m00(), affine3.m01(), affine3.m02(), affine3.m03(),
                affine3.m10(), affine3.m11(), affine3.m12(), affine3.m13(),
                affine3.m20(), affine3.m21(), affine3.m22(), affine3.m23()
        );
    }

    public Affine3F32(float m00, float m01, float m02, float m03,
                      float m10, float m11, float m12, float m13,
                      float m20, float m21, float m22, float m23) {
        this(new Matrix3F32(
                m00, m01, m02,
                m10, m11, m12,
                m20, m21, m22
        ), new Vec3F32(m03, m13, m23));
    }

    public static Affine3F32 of(Vec3F32 translation, QuaternionF32 rotation, Vec3F32 scale) {
        return new Affine3F32(Matrix3F32.of(rotation, scale), translation);
    }

    public static Affine3F32 of(Vec3F32 translation, Vec3F32 scale) {
        return new Affine3F32(Matrix3F32.fromScale(scale), translation);
    }

    public static Affine3F32 of(QuaternionF32 rotation, Vec3F32 scale) {
        return new Affine3F32(Matrix3F32.of(rotation, scale), Vec3F32.ZERO);
    }

    public static Affine3F32 fromColumns(Vec3F32 column0, Vec3F32 column1, Vec3F32 column2, Vec3F32 column3) {
        return new Affine3F32(Matrix3F32.fromColumns(column0, column1, column2), column3);
    }

    public static Affine3F32 fromTranslation(Vec3F32 translation) {
        return new Affine3F32(Matrix3F32.IDENTITY, translation);
    }

    public static Affine3F32 fromRotation(QuaternionF32 rotation) {
        return new Affine3F32(Matrix3F32.fromRotation(rotation), Vec3F32.ZERO);
    }

    public static Affine3F32 fromScale(Vec3F32 scale) {
        return new Affine3F32(Matrix3F32.fromScale(scale), Vec3F32.ZERO);
    }

    @Override
    public Float m00() {
        return matrix3.m00();
    }

    @Override
    public Float m01() {
        return matrix3.m01();
    }

    @Override
    public Float m02() {
        return matrix3.m02();
    }

    @Override
    public Float m03() {
        return translation.x();
    }

    @Override
    public Float m10() {
        return matrix3.m10();
    }

    @Override
    public Float m11() {
        return matrix3.m11();
    }

    @Override
    public Float m12() {
        return matrix3.m12();
    }

    @Override
    public Float m13() {
        return translation.y();
    }

    @Override
    public Float m20() {
        return matrix3.m20();
    }

    @Override
    public Float m21() {
        return matrix3.m21();
    }

    @Override
    public Float m22() {
        return matrix3.m22();
    }

    @Override
    public Float m23() {
        return translation.z();
    }

    @Override
    public Float m30() {
        return 0f;
    }

    @Override
    public Float m31() {
        return 0f;
    }

    @Override
    public Float m32() {
        return 0f;
    }

    @Override
    public Float m33() {
        return 1f;
    }

    public Vec3F32 column0() {
        return matrix3.column0();
    }

    public Vec3F32 column1() {
        return matrix3.column1();
    }

    public Vec3F32 column2() {
        return matrix3.column2();
    }

    public Vec3F32 column3() {
        return translation;
    }

    public static final value class Ops implements FloatingAffine3Ops<Affine3F32, Matrix3F32, Vec3F32, QuaternionF32, Float> {

        @Override
        @AliasExclude
        public Affine3F32 of(Float m00, Float m01, Float m02, Float m03,
                             Float m10, Float m11, Float m12, Float m13,
                             Float m20, Float m21, Float m22, Float m23) {
            return new Affine3F32(
                    m00, m01, m02, m03,
                    m10, m11, m12, m13,
                    m20, m21, m22, m23
            );
        }

        @Override
        @AliasExclude
        public Affine3F32 of(Matrix3F32 matrix3, Vec3F32 translation) {
            return new Affine3F32(matrix3, translation);
        }

        @Override
        @AliasExclude
        public Affine3F32 of(Vec3F32 translation, QuaternionF32 rotation, Vec3F32 scale) {
            return Affine3F32.of(translation, rotation, scale);
        }

        @Override
        @AliasExclude
        public Affine3F32 of(Vec3F32 translation, Vec3F32 scale) {
            return Affine3F32.of(translation, scale);
        }

        @Override
        @AliasExclude
        public Affine3F32 of(QuaternionF32 rotation, Vec3F32 scale) {
            return Affine3F32.of(rotation, scale);
        }

        @Override
        @AliasExclude
        public Affine3F32 fromColumns(Vec3F32 column0, Vec3F32 column1, Vec3F32 column2, Vec3F32 column3) {
            return Affine3F32.fromColumns(column0, column1, column2, column3);
        }

        @Override
        @AliasExclude
        public Affine3F32 fromTranslation(Vec3F32 translation) {
            return Affine3F32.fromTranslation(translation);
        }

        @Override
        @AliasExclude
        public Affine3F32 fromRotation(QuaternionF32 rotation) {
            return Affine3F32.fromRotation(rotation);
        }

        @Override
        @AliasExclude
        public Affine3F32 fromScale(Vec3F32 scale) {
            return Affine3F32.fromScale(scale);
        }

        @Override
        @AliasExclude
        public Affine3F32 identity() {
            return IDENTITY;
        }

        @Override
        @AliasExclude
        public Affine3F32 zero() {
            return ZERO;
        }

        @Override
        @AliasExclude
        public Affine3F32 one() {
            return ONE;
        }

        @Override
        public Matrix3F32 matrix3(Affine3F32 affine) {
            return affine.matrix3;
        }

        @Override
        public Vec3F32 translation(Affine3F32 affine) {
            return affine.translation;
        }

        @Override
        public Vec3F32 column0(Affine3F32 affine) {
            return affine.column0();
        }

        @Override
        public Vec3F32 column1(Affine3F32 affine) {
            return affine.column1();
        }

        @Override
        public Vec3F32 column2(Affine3F32 affine) {
            return affine.column2();
        }

        @Override
        public Vec3F32 column3(Affine3F32 affine) {
            return affine.column3();
        }

        @Override
        public Affine3F32 transpose(Affine3F32 affine) {
            return new Affine3F32(Matrix3F32.OPS.transpose(affine.matrix3), affine.translation);
        }

        @Override
        public Float determinant(Affine3F32 affine) {
            return Matrix3F32.OPS.determinant(affine.matrix3);
        }

        @Override
        public Affine3F32 inverse(Affine3F32 affine) throws ArithmeticException {
            final var mat3 = Matrix3F32.OPS.inverse(affine.matrix3);
            return new Affine3F32(mat3, Vec3F32.OPS.negated(Matrix3F32.OPS.multiply(mat3, affine.translation)));
        }

        @Override
        public Affine3F32 normalMatrix(Affine3F32 affine) throws ArithmeticException {
            return new Affine3F32(Matrix3F32.OPS.normalMatrix(affine.matrix3), Vec3F32.ZERO);
        }

        @Override
        public boolean isSingular(Affine3F32 affine) {
            return Matrix3F32.OPS.isSingular(affine.matrix3);
        }

        @Override
        public Affine3F32 add(Affine3F32 affine1, Affine3F32 affine2) {
            return new Affine3F32(
                    Matrix3F32.OPS.add(affine1.matrix3, affine2.matrix3),
                    Vec3F32.OPS.add(affine1.translation, affine2.translation)
            );
        }

        @Override
        public Affine3F32 subtract(Affine3F32 affine1, Affine3F32 affine2) {
            return new Affine3F32(
                    Matrix3F32.OPS.subtract(affine1.matrix3, affine2.matrix3),
                    Vec3F32.OPS.subtract(affine1.translation, affine2.translation)
            );
        }

        @Override
        public Affine3F32 multiply(Affine3F32 affine, Float scalar) {
            return new Affine3F32(
                    Matrix3F32.OPS.multiply(affine.matrix3, scalar),
                    Vec3F32.OPS.multiply(affine.translation, scalar)
            );
        }

        @Override
        public Vec3F32 multiply(Affine3F32 affine, Vec3F32 vector) {
            // Same as mat3 * vec3 + translation, but doing it this way I also get slightly more numerical precision.
            return new Vec3F32(
                    fma(affine.matrix3.m00(), vector.x(), fma(affine.matrix3.m01(), vector.y(), fma(affine.matrix3.m02(), vector.z(), affine.translation.x()))),
                    fma(affine.matrix3.m10(), vector.x(), fma(affine.matrix3.m11(), vector.y(), fma(affine.matrix3.m12(), vector.z(), affine.translation.y()))),
                    fma(affine.matrix3.m20(), vector.x(), fma(affine.matrix3.m21(), vector.y(), fma(affine.matrix3.m22(), vector.z(), affine.translation.z())))
            );
        }

        @Override
        public Affine3F32 multiply(Affine3F32 affine1, Affine3F32 affine2) {
            return new Affine3F32(
                    Matrix3F32.OPS.multiply(affine1.matrix3, affine2.matrix3),
                    multiply(affine1, affine2.translation)
            );
        }

        @Override
        public Affine3F32 divide(Affine3F32 affine1, Affine3F32 affine2) throws ArithmeticException {
            return multiply(affine1, inverse(affine2));
        }

        @Override
        public Affine3F32 remainder(Affine3F32 affine1, Affine3F32 affine2) {
            return new Affine3F32(
                    Matrix3F32.OPS.remainder(affine1.matrix3, affine2.matrix3),
                    Vec3F32.OPS.remainder(affine1.translation, affine2.translation)
            );
        }

        @Override
        public Affine3F32 negated(Affine3F32 affine) {
            return new Affine3F32(
                    Matrix3F32.OPS.negated(affine.matrix3),
                    Vec3F32.OPS.negated(affine.translation)
            );
        }

        @Override
        public VectorOps<Vec3F32, Float> vectorOps() {
            return Vec3F32.OPS;
        }
    }
}
