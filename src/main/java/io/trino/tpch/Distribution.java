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

import com.google.common.collect.ImmutableList;
import io.airlift.slice.Slice;
import io.airlift.slice.Slices;

import java.util.List;
import java.util.Map;
import java.util.Map.Entry;

import static com.google.common.base.MoreObjects.toStringHelper;
import static com.google.common.base.Preconditions.checkState;
import static java.util.Objects.requireNonNull;

public class Distribution
{
    private final String name;
    private final List<String> values;
    private final List<Slice> valueSlices;
    private final int[] weights;
    private final int[] distribution;
    private final int maxWeight;

    public Distribution(String name, Map<String, Integer> distribution)
    {
        this.name = requireNonNull(name, "name is null");
        requireNonNull(distribution, "distribution is null");

        ImmutableList.Builder<String> values = ImmutableList.builder();
        ImmutableList.Builder<Slice> valueSlices = ImmutableList.builder();
        this.weights = new int[distribution.size()];

        int runningWeight = 0;
        int index = 0;
        boolean isValidDistribution = true;
        for (Entry<String, Integer> entry : distribution.entrySet()) {
            values.add(entry.getKey());
            valueSlices.add(Slices.utf8Slice(entry.getKey()));

            runningWeight += entry.getValue();
            weights[index] = runningWeight;

            isValidDistribution &= entry.getValue() > 0;

            index++;
        }
        this.values = values.build();
        this.valueSlices = valueSlices.build();

        // "nations" is hack and not a valid distribution so we need to skip it
        if (isValidDistribution) {
            this.maxWeight = weights[weights.length - 1];
            this.distribution = new int[maxWeight];

            index = 0;
            for (int valueIndex = 0; valueIndex < this.values.size(); valueIndex++) {
                int count = distribution.get(this.values.get(valueIndex));
                for (int i = 0; i < count; i++) {
                    this.distribution[index] = valueIndex;
                    index++;
                }
            }
        }
        else {
            this.maxWeight = -1;
            this.distribution = null;
        }
    }

    public String getValue(int index)
    {
        return values.get(index);
    }

    Slice getValueSlice(int index)
    {
        return valueSlices.get(index);
    }

    public List<String> getValues()
    {
        return values;
    }

    public List<Slice> getValueSlices()
    {
        return valueSlices;
    }

    public int getWeight(int index)
    {
        return weights[index];
    }

    public int size()
    {
        return values.size();
    }

    public String randomValue(RandomInt randomInt)
    {
        checkState(distribution != null, "%s does not have a distribution", name);

        int randomValue = randomInt.nextInt(0, maxWeight - 1);
        return values.get(distribution[randomValue]);
    }

    Slice randomValueSlice(RandomInt randomInt)
    {
        checkState(distribution != null, "%s does not have a distribution", name);

        int randomValue = randomInt.nextInt(0, maxWeight - 1);
        return valueSlices.get(distribution[randomValue]);
    }

    @Override
    public String toString()
    {
        return toStringHelper(this)
                .add("name", name)
                .toString();
    }
}
