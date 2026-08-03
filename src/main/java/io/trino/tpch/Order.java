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
import static com.google.common.base.Preconditions.checkArgument;
import static io.trino.tpch.GenerateUtils.formatDate;
import static java.util.Objects.requireNonNull;

public record Order(
        long rowNumber,
        long orderKey,
        long customerKey,
        char orderStatus,
        long totalPriceInCents,
        int orderDate,
        Slice orderPriority,
        Slice clerk,
        int shipPriority,
        Slice comment)
        implements TpchEntity
{
    public Order
    {
        checkArgument(orderStatus <= 0x7F, "orderStatus must be ASCII");
        requireNonNull(orderPriority, "orderPriority is null");
        requireNonNull(clerk, "clerk is null");
        requireNonNull(comment, "comment is null");
    }

    public double totalPrice()
    {
        return totalPriceInCents / 100.0;
    }

    @Override
    public Slice toLine()
    {
        // Sized to fit the widest Order row without resizing
        return new LineBuilder(224)
                .append(orderKey).append('|')
                .append(customerKey).append('|')
                .append(orderStatus).append('|')
                .appendMoney(totalPriceInCents).append('|')
                .append(formatDate(orderDate)).append('|')
                .append(orderPriority).append('|')
                .append(clerk).append('|')
                .append(shipPriority).append('|')
                .append(comment).append('|')
                .toSlice();
    }

    @Override
    public String toString()
    {
        return toStringHelper(this)
                .add("rowNumber", rowNumber)
                .add("orderKey", orderKey)
                .add("customerKey", customerKey)
                .add("orderStatus", orderStatus)
                .add("totalPriceInCents", totalPriceInCents)
                .add("orderDate", orderDate)
                .add("orderPriority", orderPriority.toStringUtf8())
                .add("clerk", clerk.toStringUtf8())
                .add("shipPriority", shipPriority)
                .add("comment", comment.toStringUtf8())
                .toString();
    }
}
