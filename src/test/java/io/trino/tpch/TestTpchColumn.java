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

import com.google.common.base.Splitter;
import io.airlift.slice.Slices;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.function.Consumer;
import java.util.stream.Stream;

import static io.trino.tpch.GenerateUtils.formatDate;
import static io.trino.tpch.GenerateUtils.formatMoney;
import static java.util.Arrays.asList;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

public class TestTpchColumn
{
    @Test
    public void testAllColumnNamesHaveValidPrefixes()
    {
        forEachTpchColumn(column -> {
            String columnName = column.getColumnName();
            assertThat(hasValidColumnPrefix(columnName))
                    .as("Invalid column name prefix for column %s (%s)", column, columnName)
                    .isTrue();
        });
    }

    @Test
    public void testForbidsInvalidTpchPrefixes()
    {
        assertThat(hasValidColumnPrefix("order")).isFalse();
        assertThat(hasValidColumnPrefix("z_order")).isFalse();
    }

    @Test
    public void testColumnValuesMatchToLine()
    {
        for (TpchTable<?> table : TpchTable.getTables()) {
            assertTableColumnValuesMatchToLine(table);
        }
    }

    private static <E extends TpchEntity> void assertTableColumnValuesMatchToLine(TpchTable<E> table)
    {
        List<TpchColumn<E>> columns = table.getColumns();
        int rowCount = 0;
        for (E entity : table.createGenerator(0.01, 1, 1)) {
            List<String> fields = Splitter.on('|').splitToList(entity.toLine().toStringUtf8());
            assertThat(fields).hasSize(columns.size() + 1);
            assertThat(fields.getLast()).isEmpty();

            for (int i = 0; i < columns.size(); i++) {
                TpchColumn<E> column = columns.get(i);
                String expected = fields.get(i);
                switch (column.getType().getBase()) {
                    case IDENTIFIER -> assertThat(Long.toString(column.getIdentifier(entity)))
                            .as("%s.%s", table.getTableName(), column.getColumnName())
                            .isEqualTo(expected);
                    case INTEGER -> assertThat(Integer.toString(column.getInteger(entity)))
                            .as("%s.%s", table.getTableName(), column.getColumnName())
                            .isEqualTo(expected);
                    case DOUBLE -> {
                        assertThat(column.getDouble(entity))
                                .as("%s.%s (double)", table.getTableName(), column.getColumnName())
                                .isEqualTo(Double.parseDouble(expected));
                        String formatted = column == LineItemColumn.QUANTITY
                                ? Long.toString(column.getIdentifier(entity) / 100)
                                : formatMoney(column.getIdentifier(entity));
                        assertThat(formatted)
                                .as("%s.%s (cents)", table.getTableName(), column.getColumnName())
                                .isEqualTo(expected);
                    }
                    case DATE -> {
                        assertThat(formatDate(column.getDate(entity)).toStringUtf8())
                                .as("%s.%s (date)", table.getTableName(), column.getColumnName())
                                .isEqualTo(expected);
                        assertThat(column.getSlice(entity).toStringUtf8())
                                .as("%s.%s (slice)", table.getTableName(), column.getColumnName())
                                .isEqualTo(expected);
                    }
                    case VARCHAR -> assertThat(column.getSlice(entity).toStringUtf8())
                            .as("%s.%s", table.getTableName(), column.getColumnName())
                            .isEqualTo(expected);
                }
            }

            if (++rowCount >= 100) {
                break;
            }
        }
        assertThat(rowCount).isGreaterThan(0);
    }

    @Test
    public void testLineBuilderLongMinValue()
    {
        assertThat(new LineBuilder(16).append(Long.MIN_VALUE).toSlice().toStringUtf8())
                .isEqualTo(Long.toString(Long.MIN_VALUE));
    }

    @Test
    public void testRandomStringSequenceZeroCount()
    {
        RandomStringSequence sequence = new RandomStringSequence(1, 0, Distributions.getDefaultDistributions().getPartColors());
        assertThat(sequence.nextValue().toStringUtf8()).isEmpty();
    }

    @Test
    public void testOrderRejectsNonAsciiStatus()
    {
        assertThatThrownBy(() -> new Order(1, 1, 1, '\u00E9', 0, 0, Slices.EMPTY_SLICE, Slices.EMPTY_SLICE, 0, Slices.EMPTY_SLICE))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("ASCII");
    }

    @Test
    public void testEntityToStringRendersUtf8()
    {
        Region region = new Region(1, 0, Slices.utf8Slice("AFRICA"), Slices.utf8Slice("comment"));
        assertThat(region.toString())
                .contains("name=AFRICA")
                .contains("comment=comment")
                .doesNotContain("Slice{");
    }

    private boolean hasValidColumnPrefix(String columnName)
    {
        String columnNameLowercase = columnName.toLowerCase();
        return Stream.of("p_", "ps_", "l_", "o_", "s_", "c_", "n_", "r_")
                .anyMatch(columnNameLowercase::startsWith);
    }

    @Test
    public void testSimplifiedColumnNamesAreSuffixesOfColumnNames()
    {
        forEachTpchColumn(column -> assertThat(column.getSimplifiedColumnName()).isEqualTo(stripPrefix(column.getColumnName())));
    }

    private String stripPrefix(String columnName)
    {
        return columnName.replaceFirst("\\w{1,2}_", "");
    }

    private void forEachTpchColumn(Consumer<TpchColumn> columnConsumer)
    {
        List<Class<? extends TpchColumn>> columnEnums = asList(
                CustomerColumn.class,
                LineItemColumn.class,
                NationColumn.class,
                OrderColumn.class,
                PartColumn.class,
                PartSupplierColumn.class,
                RegionColumn.class,
                SupplierColumn.class);

        columnEnums.forEach((Class<? extends TpchColumn> columnEnumClass) -> {
            asList(columnEnumClass.getEnumConstants()).forEach(columnConsumer::accept);
        });
    }
}
