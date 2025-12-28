import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.*;

public class Main
{
    /// Вспомогательный метод для нахождения оригинального имени состояния
    private static String findOriginalStateName(String cleanName, List<List<String>> lstStr)
    {
        for (int i = 1; i < lstStr.size(); i++)
        {
            String original = lstStr.get(i).get(0);
            String cleaned = original.replace(">", "").replace(".", "");
            if (cleaned.equals(cleanName))
                return original;
        }
        return cleanName;
    }

    public static void main(String[] args) throws IOException
    {
        String path = "src/file.txt";
        List<List<String>> lstStr = Files.lines(Paths.get(path))
                .map(x -> Arrays.asList(x.split(";"))).collect(java.util.stream.Collectors.toList());

        String startState = "";
        for (int i = 1; i < lstStr.size(); i++)
        {
            String stateName = lstStr.get(i).get(0);
            if (stateName.startsWith(">"))
            {
                startState = stateName;
                break;
            }
        }

        Set<String> reachableStates = new HashSet<>();
        Queue<String> queue = new LinkedList<>();
        if (!startState.isEmpty())
        {
            queue.add(startState);
            reachableStates.add(startState);
        }

        Map<String, Integer> stateIndexMap = new HashMap<>();
        for (int i = 1; i < lstStr.size(); i++)
        {
            String originalName = lstStr.get(i).get(0);
            String cleanName = originalName.replace(">", "").replace(".", "");
            stateIndexMap.put(cleanName, i);
        }

        while (!queue.isEmpty())
        {
            String currentState = queue.poll();
            String cleanCurrent = currentState.replace(">", "").replace(".", "");
            Integer idx = stateIndexMap.get(cleanCurrent);
            if (idx == null) continue;

            List<String> transitions = lstStr.get(idx);

            for (int col = 1; col < transitions.size(); col++)
            {
                String cell = transitions.get(col);
                if (cell == null || cell.isEmpty()) continue;

                if (cell.startsWith("{"))
                {
                    String content = cell.substring(1, cell.length() - 1);
                    String[] states = content.split(",");
                    for (String s : states)
                    {
                        s = s.trim();
                        if (!s.isEmpty())
                        {
                            String stateWithMarkers = findOriginalStateName(s, lstStr);
                            if (!reachableStates.contains(stateWithMarkers))
                            {
                                reachableStates.add(stateWithMarkers);
                                queue.add(stateWithMarkers);
                            }
                        }
                    }
                }
                else
                {
                    String stateWithMarkers = findOriginalStateName(cell, lstStr);
                    if (!reachableStates.contains(stateWithMarkers))
                    {
                        reachableStates.add(stateWithMarkers);
                        queue.add(stateWithMarkers);
                    }
                }
            }
        }

        for (int i = lstStr.size() - 1; i >= 1; i--)
        {
            String stateName = lstStr.get(i).get(0);
            String cleanName = stateName.replace(">", "").replace(".", "");
            String nameWithMarkers = findOriginalStateName(cleanName, lstStr);
            if (!reachableStates.contains(nameWithMarkers))
                lstStr.remove(i);

        }

        for (int j = 0; j < lstStr.size(); j++)
            System.out.println(lstStr.get(j));

    }
}