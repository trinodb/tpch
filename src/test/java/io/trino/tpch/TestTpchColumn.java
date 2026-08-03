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
import org.testng.annotations.Test;

import java.util.List;
import java.util.function.Consumer;
import java.util.stream.Stream;

import static io.trino.tpch.GenerateUtils.formatDate;
import static io.trino.tpch.GenerateUtils.formatMoney;
import static java.lang.String.format;
import static java.util.Arrays.asList;
import static org.testng.Assert.assertEquals;
import static org.testng.Assert.assertFalse;
import static org.testng.Assert.assertThrows;
import static org.testng.Assert.assertTrue;

public class TestTpchColumn
{
    @Test
    public void testAllColumnNamesHaveValidPrefixes()
    {
        forEachTpchColumn(column -> {
            String columnName = column.getColumnName();
            assertTrue(hasValidColumnPrefix(columnName),
                    format("Invalid column name prefix for column %s (%s)", column, columnName));
        });
    }

    @Test
    public void testForbidsInvalidTpchPrefixes()
    {
        assertFalse(hasValidColumnPrefix("order"));
        assertFalse(hasValidColumnPrefix("z_order"));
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
            assertEquals(fields.size(), columns.size() + 1);
            assertEquals(fields.getLast(), "");

            for (int i = 0; i < columns.size(); i++) {
                TpchColumn<E> column = columns.get(i);
                String expected = fields.get(i);
                switch (column.getType().getBase()) {
                    case IDENTIFIER -> assertEquals(Long.toString(column.getIdentifier(entity)), expected,
                            format("%s.%s", table.getTableName(), column.getColumnName()));
                    case INTEGER -> assertEquals(Integer.toString(column.getInteger(entity)), expected,
                            format("%s.%s", table.getTableName(), column.getColumnName()));
                    case DOUBLE -> {
                        assertEquals(column.getDouble(entity), Double.parseDouble(expected),
                                format("%s.%s (double)", table.getTableName(), column.getColumnName()));
                        String formatted = column == LineItemColumn.QUANTITY
                                ? Long.toString(column.getIdentifier(entity) / 100)
                                : formatMoney(column.getIdentifier(entity));
                        assertEquals(formatted, expected,
                                format("%s.%s (cents)", table.getTableName(), column.getColumnName()));
                    }
                    case DATE -> {
                        assertEquals(formatDate(column.getDate(entity)).toStringUtf8(), expected,
                                format("%s.%s (date)", table.getTableName(), column.getColumnName()));
                        assertEquals(column.getSlice(entity).toStringUtf8(), expected,
                                format("%s.%s (slice)", table.getTableName(), column.getColumnName()));
                    }
                    case VARCHAR -> assertEquals(column.getSlice(entity).toStringUtf8(), expected,
                            format("%s.%s", table.getTableName(), column.getColumnName()));
                }
            }

            if (++rowCount >= 100) {
                break;
            }
        }
        assertTrue(rowCount > 0);
    }

    @Test
    public void testLineBuilderLongMinValue()
    {
        assertEquals(new LineBuilder(16).append(Long.MIN_VALUE).toSlice().toStringUtf8(), Long.toString(Long.MIN_VALUE));
    }

    @Test
    public void testRandomStringSequenceZeroCount()
    {
        RandomStringSequence sequence = new RandomStringSequence(1, 0, Distributions.getDefaultDistributions().getPartColors());
        assertEquals(sequence.nextValue().toStringUtf8(), "");
    }

    @Test
    public void testOrderRejectsNonAsciiStatus()
    {
        assertThrows(IllegalArgumentException.class,
                () -> new Order(1, 1, 1, '\u00E9', 0, 0, Slices.EMPTY_SLICE, Slices.EMPTY_SLICE, 0, Slices.EMPTY_SLICE));
    }

    @Test
    public void testEntityToStringRendersUtf8()
    {
        Region region = new Region(1, 0, Slices.utf8Slice("AFRICA"), Slices.utf8Slice("comment"));
        assertTrue(region.toString().contains("name=AFRICA"));
        assertTrue(region.toString().contains("comment=comment"));
        assertFalse(region.toString().contains("Slice{"));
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
        forEachTpchColumn(column -> assertEquals(column.getSimplifiedColumnName(), stripPrefix(column.getColumnName())));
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
