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

public record Part(
        long rowNumber,
        long partKey,
        Slice name,
        Slice manufacturer,
        Slice brand,
        Slice type,
        int size,
        Slice container,
        long retailPriceInCents,
        Slice comment)
        implements TpchEntity
{
    public Part
    {
        requireNonNull(name, "name is null");
        requireNonNull(manufacturer, "manufacturer is null");
        requireNonNull(brand, "brand is null");
        requireNonNull(type, "type is null");
        requireNonNull(container, "container is null");
        requireNonNull(comment, "comment is null");
    }

    public double retailPrice()
    {
        return retailPriceInCents / 100.0;
    }

    @Override
    public Slice toLine()
    {
        // Sized to fit the widest Part row without resizing
        return new LineBuilder(192)
                .append(partKey).append('|')
                .append(name).append('|')
                .append(manufacturer).append('|')
                .append(brand).append('|')
                .append(type).append('|')
                .append(size).append('|')
                .append(container).append('|')
                .appendMoney(retailPriceInCents).append('|')
                .append(comment).append('|')
                .toSlice();
    }

    @Override
    public String toString()
    {
        return toStringHelper(this)
                .add("rowNumber", rowNumber)
                .add("partKey", partKey)
                .add("name", name.toStringUtf8())
                .add("manufacturer", manufacturer.toStringUtf8())
                .add("brand", brand.toStringUtf8())
                .add("type", type.toStringUtf8())
                .add("size", size)
                .add("container", container.toStringUtf8())
                .add("retailPriceInCents", retailPriceInCents)
                .add("comment", comment.toStringUtf8())
                .toString();
    }
}
