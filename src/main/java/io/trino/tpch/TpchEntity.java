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

/**
 * Represents a generated TPC-H table row.
 * <p>
 * {@link Slice} values returned by entity record accessors may be shared across rows and must
 * not be modified. Comment slices are views into the shared {@link TextPool} (~300 MB), so
 * callers retaining values should copy them to avoid pinning the pool.
 */
public sealed interface TpchEntity
        permits Customer,
                LineItem,
                Nation,
                Order,
                Part,
                PartSupplier,
                Region,
                Supplier
{
    long rowNumber();

    Slice toLine();
}
