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
import org.lidiuma.math.vector.Vec3F64;
import static org.lidiuma.math.internal.AnnotationConst.*;

@FactoryAlias(methodName = MATRIX3_FACTORY, outputClass = MATRIX_OUT)
public value record Matrix3F64(
        // I'm not using an array because it's an identity object, and this reads and feels better to work with.
        @Override Double m00, @Override Double m01, @Override Double m02,
        @Override Double m10, @Override Double m11, @Override Double m12,
        @Override Double m20, @Override Double m21, @Override Double m22
) implements Matrix3<Double> {

    @FieldAlias(outputClass = MATRIX_OUT)
    public static final Ops OPS = new Ops();

    /// A constructor creating a specialized matrix from a generic matrix.
    @AliasExclude // This method can be a performance sink if used inappropriately, so I exclude it from the alias.
    public Matrix3F64(Matrix3<Double> matrix3) {
        this(
                matrix3.m00(), matrix3.m01(), matrix3.m02(),
                matrix3.m10(), matrix3.m11(), matrix3.m12(),
                matrix3.m20(), matrix3.m21(), matrix3.m22()
        );
    }

    @AliasExclude
    public Matrix3F64(Affine3F64 affine) {
        this(
                affine.m00(), affine.m01(), affine.m02(),
                affine.m10(), affine.m11(), affine.m12(),
                affine.m20(), affine.m21(), affine.m22()
        );
    }

    public static final value class Ops implements Matrix3Ops<Matrix3F64, Vec3F64, Double> {

        private Ops() {}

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
        @NamedAlias(methodName = ZERO_FACTORY + UPPER_MATRIX3_FACTORY + F64)
        public Matrix3F64 zero() {
            return Matrix3Ops.super.zero();
        }

        @Override
        @NamedAlias(methodName = ONE_FACTORY + UPPER_MATRIX3_FACTORY + F64)
        public Matrix3F64 one() {
            return Matrix3Ops.super.one();
        }

        @Override
        @NamedAlias(methodName = IDENTITY_FACTORY + UPPER_MATRIX3_FACTORY + F64)
        public Matrix3F64 identity() {
            return Matrix3Ops.super.identity();
        }

        @Override
        @AliasExclude
        public Vec3F64.Ops vectorOps() {
            return Vec3F64.OPS;
        }
    }
}
