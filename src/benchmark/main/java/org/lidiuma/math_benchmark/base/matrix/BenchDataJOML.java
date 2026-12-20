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

package org.lidiuma.math_benchmark.base.matrix;

import org.joml2.Float3;
import org.joml2.FloatQuat;
import java.util.Random;

public value record BenchDataJOML(
        Float3 translation,
        Float3 axis, float angle,
        FloatQuat quat,
        Float3 scale,
        Float3 pos
) {

    private static final Random r = new Random();

    public static BenchDataJOML random() {
        final var axis = new Float3(r.nextFloat(), r.nextFloat(), r.nextFloat()).normalize();
        return new BenchDataJOML(
                new Float3(r.nextFloat(), r.nextFloat(), r.nextFloat()),
                axis, (float) Math.toRadians(r.nextFloat(0f, 360f)),
                new FloatQuat(r.nextFloat(), r.nextFloat(), r.nextFloat(), r.nextFloat()),
                new Float3(r.nextFloat(), r.nextFloat(), r.nextFloat()),
                new Float3(r.nextFloat(), r.nextFloat(), r.nextFloat())
        );
    }
}
