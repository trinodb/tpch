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

import static com.google.common.base.MoreObjects.toStringHelper;
import static java.util.Objects.requireNonNull;

public record Nation(
        long rowNumber,
        long nationKey,
        Slice name,
        long regionKey,
        Slice comment)
        implements TpchEntity
{
    public Nation
    {
        requireNonNull(name, "name is null");
        requireNonNull(comment, "comment is null");
    }

    @Override
    public Slice toLine()
    {
        // Sized to fit the widest Nation row without resizing
        return new LineBuilder(192)
                .append(nationKey).append('|')
                .append(name).append('|')
                .append(regionKey).append('|')
                .append(comment).append('|')
                .toSlice();
    }

    @Override
    public String toString()
    {
        return toStringHelper(this)
                .add("rowNumber", rowNumber)
                .add("nationKey", nationKey)
                .add("name", name.toStringUtf8())
                .add("regionKey", regionKey)
                .add("comment", comment.toStringUtf8())
                .toString();
    }
}
