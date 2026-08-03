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

public record Customer(
        long rowNumber,
        long customerKey,
        Slice name,
        Slice address,
        long nationKey,
        Slice phone,
        long accountBalanceInCents,
        Slice marketSegment,
        Slice comment)
        implements TpchEntity
{
    public Customer
    {
        requireNonNull(name, "name is null");
        requireNonNull(address, "address is null");
        requireNonNull(phone, "phone is null");
        requireNonNull(marketSegment, "marketSegment is null");
        requireNonNull(comment, "comment is null");
    }

    public double accountBalance()
    {
        return accountBalanceInCents / 100.0;
    }

    @Override
    public Slice toLine()
    {
        // Sized to fit the widest Customer row without resizing
        return new LineBuilder(256)
                .append(customerKey).append('|')
                .append(name).append('|')
                .append(address).append('|')
                .append(nationKey).append('|')
                .append(phone).append('|')
                .appendMoney(accountBalanceInCents).append('|')
                .append(marketSegment).append('|')
                .append(comment).append('|')
                .toSlice();
    }

    @Override
    public String toString()
    {
        return toStringHelper(this)
                .add("rowNumber", rowNumber)
                .add("customerKey", customerKey)
                .add("name", name.toStringUtf8())
                .add("address", address.toStringUtf8())
                .add("nationKey", nationKey)
                .add("phone", phone.toStringUtf8())
                .add("accountBalanceInCents", accountBalanceInCents)
                .add("marketSegment", marketSegment.toStringUtf8())
                .add("comment", comment.toStringUtf8())
                .toString();
    }
}
