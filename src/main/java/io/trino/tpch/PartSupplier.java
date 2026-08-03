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

import static io.trino.tpch.GenerateUtils.appendMoney;
import static java.util.Objects.requireNonNull;

public record PartSupplier(
        long rowNumber,
        long partKey,
        long supplierKey,
        int availableQuantity,
        long supplyCostInCents,
        String comment)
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
    public String toLine()
    {
        StringBuilder builder = new StringBuilder(256)
                .append(partKey).append('|')
                .append(supplierKey).append('|')
                .append(availableQuantity).append('|');
        appendMoney(builder, supplyCostInCents).append('|');
        return builder
                .append(comment).append('|')
                .toString();
    }
}
