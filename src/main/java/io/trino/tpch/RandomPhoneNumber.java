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

public class RandomPhoneNumber
        extends AbstractRandomInt
{
    // limited by country codes in phone numbers
    private static final int NATIONS_MAX = 90;

    public RandomPhoneNumber(long seed)
    {
        this(seed, 1);
    }

    public RandomPhoneNumber(long seed, int expectedRowCount)
    {
        super(seed, 3 * expectedRowCount);
    }

    public Slice nextValue(long nationKey)
    {
        // all segments are always at their full width, so the number can be
        // written directly into a fixed-size buffer
        byte[] buffer = new byte[15];
        writeDigits(buffer, 0, 2, (int) (10 + (nationKey % NATIONS_MAX)));
        buffer[2] = '-';
        writeDigits(buffer, 3, 3, nextInt(100, 999));
        buffer[6] = '-';
        writeDigits(buffer, 7, 3, nextInt(100, 999));
        buffer[10] = '-';
        writeDigits(buffer, 11, 4, nextInt(1000, 9999));
        return Slices.wrappedBuffer(buffer);
    }

    private static void writeDigits(byte[] buffer, int offset, int length, int value)
    {
        for (int i = offset + length - 1; i >= offset; i--) {
            buffer[i] = (byte) ('0' + (value % 10));
            value /= 10;
        }
    }
}
