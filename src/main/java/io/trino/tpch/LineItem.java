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
import static io.trino.tpch.GenerateUtils.formatDate;
import static java.util.Objects.requireNonNull;

public record LineItem(
        long rowNumber,
        long orderKey,
        long partKey,
        long supplierKey,
        int lineNumber,
        long quantity,
        long extendedPriceInCents,
        long discountPercent,
        long taxPercent,
        Slice returnFlag,
        Slice status,
        int shipDate,
        int commitDate,
        int receiptDate,
        Slice shipInstructions,
        Slice shipMode,
        Slice comment)
        implements TpchEntity
{
    public LineItem
    {
        requireNonNull(returnFlag, "returnFlag is null");
        requireNonNull(status, "status is null");
        requireNonNull(shipInstructions, "shipInstructions is null");
        requireNonNull(shipMode, "shipMode is null");
        requireNonNull(comment, "comment is null");
    }

    public double extendedPrice()
    {
        return extendedPriceInCents / 100.0;
    }

    public double discount()
    {
        return discountPercent / 100.0;
    }

    public double tax()
    {
        return taxPercent / 100.0;
    }

    @Override
    public Slice toLine()
    {
        // Sized to fit the widest LineItem row without resizing
        return new LineBuilder(192)
                .append(orderKey).append('|')
                .append(partKey).append('|')
                .append(supplierKey).append('|')
                .append(lineNumber).append('|')
                .append(quantity).append('|')
                .appendMoney(extendedPriceInCents).append('|')
                .appendMoney(discountPercent).append('|')
                .appendMoney(taxPercent).append('|')
                .append(returnFlag).append('|')
                .append(status).append('|')
                .append(formatDate(shipDate)).append('|')
                .append(formatDate(commitDate)).append('|')
                .append(formatDate(receiptDate)).append('|')
                .append(shipInstructions).append('|')
                .append(shipMode).append('|')
                .append(comment).append('|')
                .toSlice();
    }

    @Override
    public String toString()
    {
        return toStringHelper(this)
                .add("rowNumber", rowNumber)
                .add("orderKey", orderKey)
                .add("partKey", partKey)
                .add("supplierKey", supplierKey)
                .add("lineNumber", lineNumber)
                .add("quantity", quantity)
                .add("extendedPriceInCents", extendedPriceInCents)
                .add("discountPercent", discountPercent)
                .add("taxPercent", taxPercent)
                .add("returnFlag", returnFlag.toStringUtf8())
                .add("status", status.toStringUtf8())
                .add("shipDate", shipDate)
                .add("commitDate", commitDate)
                .add("receiptDate", receiptDate)
                .add("shipInstructions", shipInstructions.toStringUtf8())
                .add("shipMode", shipMode.toStringUtf8())
                .add("comment", comment.toStringUtf8())
                .toString();
    }
}
