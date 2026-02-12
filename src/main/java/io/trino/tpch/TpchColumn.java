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

import static java.util.Locale.ENGLISH;

public interface TpchColumn<E extends TpchEntity>
{
    String getColumnName();

    TpchColumnType getType();

    double getDouble(E entity);

    long getIdentifier(E entity);

    int getInteger(E entity);

    String getString(E entity);

    int getDate(E entity);

    default String getSimplifiedColumnName()
    {
        return switch (getColumnName().substring(0, 2).toLowerCase(ENGLISH)) {
            case "p_", "l_", "o_", "s_", "c_", "n_", "r_" -> getColumnName().substring(2);
            case "ps" -> {
                if (getColumnName().length() > 2 && getColumnName().charAt(2) == '_') {
                    yield getColumnName().substring(3);
                }
                yield getColumnName();
            }
            default ->  getColumnName();
        };
    }
}
