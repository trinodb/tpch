/*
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
package io.trino.tpch;

import io.airlift.slice.Slice;
import io.airlift.slice.Slices;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import static com.google.common.base.Preconditions.checkArgument;
import static java.lang.Math.max;

public class RandomStringSequence
        extends AbstractRandomInt
{
    private final int count;
    private final Distribution distribution;

    public RandomStringSequence(long seed, int count, Distribution distribution)
    {
        this(seed, count, distribution, 1);
    }

    public RandomStringSequence(long seed, int count, Distribution distribution, int expectedRowCount)
    {
        super(seed, distribution.size() * expectedRowCount);
        this.count = count;
        this.distribution = distribution;
    }

    public Slice nextValue()
    {
        List<Slice> values = new ArrayList<>(distribution.getValueSlices());
        checkArgument(count < values.size(), "Count must be less than distribution size");

        // randomize first 'count' elements of the string
        for (int currentPosition = 0; currentPosition < count; currentPosition++) {
            int swapPosition = nextInt(currentPosition, values.size() - 1);
            Collections.swap(values, currentPosition, swapPosition);
        }

        // join random words with spaces
        int length = max(0, count - 1);
        for (int i = 0; i < count; i++) {
            length += values.get(i).length();
        }

        byte[] bytes = new byte[length];
        int position = 0;
        for (int i = 0; i < count; i++) {
            if (i > 0) {
                bytes[position++] = ' ';
            }
            Slice value = values.get(i);
            value.getBytes(0, bytes, position, value.length());
            position += value.length();
        }
        return Slices.wrappedBuffer(bytes);
    }
}
