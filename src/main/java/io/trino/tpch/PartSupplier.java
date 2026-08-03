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

public record PartSupplier(
        long rowNumber,
        long partKey,
        long supplierKey,
        int availableQuantity,
        long supplyCostInCents,
        Slice comment)
        implements TpchEntity
{
    public PartSupplier
    {
        requireNonNull(comment, "comment is null");
    }

    public double getSupplyCost()
    {
        return supplyCostInCents / 100.0;
    }

    @Override
    public Slice toLine()
    {
        // Sized to fit the widest PartSupplier row without resizing
        return new LineBuilder(256)
                .append(partKey).append('|')
                .append(supplierKey).append('|')
                .append(availableQuantity).append('|')
                .appendMoney(supplyCostInCents).append('|')
                .append(comment).append('|')
                .toSlice();
    }

    @Override
    public String toString()
    {
        return toStringHelper(this)
                .add("rowNumber", rowNumber)
                .add("partKey", partKey)
                .add("supplierKey", supplierKey)
                .add("availableQuantity", availableQuantity)
                .add("supplyCostInCents", supplyCostInCents)
                .add("comment", comment.toStringUtf8())
                .toString();
    }
}
