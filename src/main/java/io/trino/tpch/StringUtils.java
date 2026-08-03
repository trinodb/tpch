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

import static com.google.common.base.Strings.padStart;
import static java.lang.Math.max;

public class StringUtils
{
    private StringUtils() {}

    public static String padWithZeros(long value, int length)
    {
        return padStart(Long.toString(value), length, '0');
    }

    /**
     * Builds names like "Customer#000000001": the ASCII prefix followed by
     * the key zero-padded to at least {@code minDigits} digits.
     */
    static Slice keyedName(String prefix, long key, int minDigits)
    {
        int digits = 1;
        for (long value = key; value >= 10; value /= 10) {
            digits++;
        }
        digits = max(digits, minDigits);

        byte[] bytes = new byte[prefix.length() + digits];
        for (int i = 0; i < prefix.length(); i++) {
            bytes[i] = (byte) prefix.charAt(i);
        }
        for (int i = bytes.length - 1; i >= prefix.length(); i--) {
            bytes[i] = (byte) ('0' + (key % 10));
            key /= 10;
        }
        return Slices.wrappedBuffer(bytes);
    }
}
