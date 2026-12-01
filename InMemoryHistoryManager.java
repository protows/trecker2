package trecker.v2_2;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class InMemoryHistoryManager implements IHistoryManager{
   //private Map<Integer, Task> historyMap = new LinkedHashMap<>();
    private int generatorHistoryMapId=1;
    
    private static final int MAX_HISTORY_SIZE = 10;
    private final List<Task> history = new ArrayList<>();
//    InMemoryHistoryManager(){
//        historyMap = new LinkedHashMap<>(){
//            @Override
//            protected boolean removeEldestEntry(Map.Entry<Integer, Task> eldest) {
//                return size() > 10;
//            }
//        };
//    }
//    
    
    @Override
     public void addHistory( Task task){
         history.add(task);
         if (history.size() > MAX_HISTORY_SIZE) {
            history.remove(0);   // remove the oldest
        }
     }
     
     @Override 
    public  List<Task> getHistory(){
          return new ArrayList<>(history);
    }
}
