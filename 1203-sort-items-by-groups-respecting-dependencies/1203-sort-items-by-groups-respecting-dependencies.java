
import java.util.*;

class Solution {

    public int[] sortItems(int n, int m, int[] group,
                           List<List<Integer>> beforeItems) {

        // Step 1: Assign unique groups to ungrouped items
        int totalGroups = m;

        for (int i = 0; i < n; i++) {
            if (group[i] == -1) {
                group[i] = totalGroups++;
            }
        }

        // Step 2: Create two graphs
        List<List<Integer>> groupGraph = new ArrayList<>();
        List<List<Integer>> itemGraph = new ArrayList<>();

        for (int i = 0; i < totalGroups; i++) {
            groupGraph.add(new ArrayList<>());
        }

        for (int i = 0; i < n; i++) {
            itemGraph.add(new ArrayList<>());
        }

        // Step 3: Create indegree arrays
        int[] groupIndegree = new int[totalGroups];
        int[] itemIndegree = new int[n];

        // Step 4: Build both graphs
        for (int i = 0; i < n; i++) {

            for (int prev : beforeItems.get(i)) {

                // Item dependency: prev -> i
                itemGraph.get(prev).add(i);

                itemIndegree[i]++;

                // Group dependency
                if (group[prev] != group[i]) {

                    groupGraph.get(group[prev]).add(group[i]);

                    groupIndegree[group[i]]++;
                }
            }
        }

        // Step 5: Topological sort of groups
        List<Integer> sortedGroups =
            topoSort(groupGraph, groupIndegree, totalGroups);

        if (sortedGroups.size() != totalGroups) {
            return new int[0];
        }

        // Step 6: Calculate item indegree within same group
        int[] localIndegree = new int[n];

        for (int u = 0; u < n; u++) {

            for (int v : itemGraph.get(u)) {

                if (group[u] == group[v]) {
                    localIndegree[v]++;
                }
            }
        }

        // Step 7: Group items together and sort them
        List<List<Integer>> groupItems = new ArrayList<>();

        for (int i = 0; i < totalGroups; i++) {
            groupItems.add(new ArrayList<>());
        }

        for (int i = 0; i < n; i++) {
            groupItems.get(group[i]).add(i);
        }

        // Step 8: Process groups in sorted order
        int[] result = new int[n];
        int index = 0;

        for (int g : sortedGroups) {

            Queue<Integer> queue = new LinkedList<>();

            // Add items having zero local indegree
            for (int item : groupItems.get(g)) {

                if (localIndegree[item] == 0) {
                    queue.offer(item);
                }
            }

            int count = 0;

            while (!queue.isEmpty()) {

                int curr = queue.poll();

                result[index++] = curr;
                count++;

                for (int next : itemGraph.get(curr)) {

                    if (group[curr] == group[next]) {

                        localIndegree[next]--;

                        if (localIndegree[next] == 0) {
                            queue.offer(next);
                        }
                    }
                }
            }

            // Cycle inside this group
            if (count != groupItems.get(g).size()) {
                return new int[0];
            }
        }

        return result;
    }

    // Kahn's Topological Sort
    public List<Integer> topoSort(
        List<List<Integer>> graph,
        int[] indegree,
        int size
    ) {

        Queue<Integer> queue = new LinkedList<>();

        for (int i = 0; i < size; i++) {

            if (indegree[i] == 0) {
                queue.offer(i);
            }
        }

        List<Integer> result = new ArrayList<>();

        while (!queue.isEmpty()) {

            int curr = queue.poll();

            result.add(curr);

            for (int next : graph.get(curr)) {

                indegree[next]--;

                if (indegree[next] == 0) {
                    queue.offer(next);
                }
            }
        }

        return result;
    }
}
