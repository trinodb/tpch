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

import java.util.Arrays;

import static com.google.common.base.Preconditions.checkArgument;
import static java.lang.Math.abs;
import static java.lang.Math.max;

/**
 * ASCII byte-buffer builder for TPC-H entity lines.
 * {@link #append(char)} writes only the low byte and assumes ASCII characters.
 */
final class LineBuilder
{
    private static final Slice LONG_MIN_VALUE = Slices.utf8Slice(Long.toString(Long.MIN_VALUE));

    private byte[] buffer;
    private int length;

    LineBuilder(int capacity)
    {
        buffer = new byte[capacity];
    }

    LineBuilder append(long value)
    {
        if (value < 0) {
            if (value == Long.MIN_VALUE) {
                return append(LONG_MIN_VALUE);
            }
            append('-');
            value = -value;
        }
        int digits = digitCount(value);
        ensureCapacity(digits);
        int position = length + digits;
        do {
            buffer[--position] = (byte) ('0' + (value % 10));
            value /= 10;
        }
        while (value != 0);
        length += digits;
        return this;
    }

    LineBuilder append(char value)
    {
        ensureCapacity(1);
        buffer[length++] = (byte) value;
        return this;
    }

    LineBuilder append(Slice slice)
    {
        int sliceLength = slice.length();
        ensureCapacity(sliceLength);
        slice.getBytes(0, buffer, length, sliceLength);
        length += sliceLength;
        return this;
    }

    LineBuilder appendMoney(long value)
    {
        checkArgument(value != Long.MIN_VALUE, "money value Long.MIN_VALUE is not supported");

        long unsignedValue = abs(value);
        long remainder = unsignedValue % 100;
        if (value < 0) {
            append('-');
        }
        return append(unsignedValue / 100)
                .append('.')
                .append((char) ('0' + (remainder / 10)))
                .append((char) ('0' + (remainder % 10)));
    }

    Slice toSlice()
    {
        return Slices.wrappedBuffer(buffer, 0, length);
    }

    private void ensureCapacity(int count)
    {
        if (length + count > buffer.length) {
            buffer = Arrays.copyOf(buffer, max(buffer.length * 2, length + count));
        }
    }

    private static int digitCount(long value)
    {
        int digits = 1;
        while (value >= 10) {
            value /= 10;
            digits++;
        }
        return digits;
    }
}
