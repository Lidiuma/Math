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

package org.lidiuma.math_benchmark.joml.matrix;

import org.joml2.Float3;
import org.joml2.Float3x4;
import org.joml2.FloatQuat;
import java.util.random.RandomGenerator;

public value class BoneAnimation {
	int size;
	Float3[] translationStart;
	FloatQuat[] rotationStart;
	Float3[] scaleStart;

	Float3[] translationEnd;
	FloatQuat[] rotationEnd;
	Float3[] scaleEnd;
	Float3x4[] inverseMatrices;
	/** Interpolation factors, drawn up front so the RNG stays out of the measured region. */
	float[] factors;

	public BoneAnimation(int count, RandomGenerator generator) {
		this.size = count;
		translationStart = new Float3[count];
		rotationStart = new FloatQuat[count];
		scaleStart = new Float3[count];

		translationEnd = new Float3[count];
		rotationEnd = new FloatQuat[count];
		scaleEnd = new Float3[count];

		inverseMatrices = new Float3x4[count];
		factors = new float[count];

		for(int i = 0;i<count;i++) {
			translationStart[i] = new Float3((float)generator.nextGaussian(), (float)generator.nextGaussian(), (float)generator.nextGaussian());
			rotationStart[i] = new FloatQuat((float)generator.nextGaussian(), (float)generator.nextGaussian(), (float)generator.nextGaussian(), (float)generator.nextGaussian()).normalize();
			scaleStart[i] = new Float3((float)generator.nextGaussian());

			translationEnd[i] = new Float3((float)generator.nextGaussian(), (float)generator.nextGaussian(), (float)generator.nextGaussian());
			rotationEnd[i] = new FloatQuat((float)generator.nextGaussian(), (float)generator.nextGaussian(), (float)generator.nextGaussian(), (float)generator.nextGaussian()).normalize();
			scaleEnd[i] = new Float3((float)generator.nextGaussian());

			inverseMatrices[i] = Float3x4.composeTRS(translationStart[i], rotationStart[i], scaleStart[i]).invert();
		}
		for(int i = 0;i<count;i++) {
			factors[i] = generator.nextFloat();
		}
	}

	public Float3x4[] process() {
		Float3x4[] results = new Float3x4[size];
		for(int i = 0;i<size;i++) {
			float t = factors[i];
			Float3 translation = translationStart[i].lerp(translationEnd[i], t);
			FloatQuat rotation = rotationStart[i].nlerp(rotationEnd[i], t);
			Float3 scale = scaleStart[i].lerp(scaleEnd[i], t);
			results[i] = Float3x4.composeTRS(translation, rotation, scale).mul(inverseMatrices[i]); // TODO use fast matrix3 * matrix3 + translation version
		}
		return results;
	}
}