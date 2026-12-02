package trecker.v2_2;
import java.util.HashMap;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
public class InMemoryTaskManager implements ITaskManager{
    private HashMap<Integer, Task> tasks;
    private HashMap<Integer, Epic> epics;
    private HashMap<Integer, Subtask> subtasks;
    private int generatorId=1;

    public InMemoryTaskManager() {
        tasks = new HashMap<>();
        epics = new HashMap<>();
        subtasks = new HashMap<>();
    }
        
    IHistoryManager hist = Managers.getDefaultHistory();

   // IHistoryManager hist = new InMemoryHistoryManager();
    

   
    // --- Методы для обычных задач ---
    @Override
    public ArrayList<Task> getAllTasks() { 
        if(tasks !=null){
            return new ArrayList<>(subtasks.values());
        }else{
           return new ArrayList<>(tasks.values());

        }
     }
    
    @Override
    public void deleteAllTasks() {
        tasks.clear();
    }
    
    @Override
    public Task getTaskById(int id) { 
        hist.addHistory(tasks.get(id));
       return tasks.get(id);
    }
    
    @Override
    public void createTask(Task task) {
        int id = generatorId++;
        if(tasks.containsKey(id)){
            return;
        }
        task.setTaskid(id);
        tasks.put(id, task);   
    }
    
    @Override
    public void updateTask(Task task) {
        int id = task.getTaskid();
        if (tasks.containsKey(id)) {
            tasks.put(id, task);
        }
    }
    
    @Override
    public void deleteTaskById(int id) {
        if (tasks.containsKey(id)) {
        tasks.remove(id);
        }
    }
    
    // --- Методы для эпиков ---
    @Override
    public void removeAllEpics(){
        subtasks.clear(); 
             epics.clear();
    }
    
    @Override
    public ArrayList<Epic> getAllEpics(){
        if(epics !=null){
                     return new ArrayList<>(epics.values()); 

        }else{
            return new ArrayList<>();
        }
        
     }
    
    @Override
    public Epic getEpicById(int id){
        hist.addHistory(epics.get(id));
        return epics.get(id);
    }
     
   @Override 
   public void updateEpic(Epic epic){
        int id = epic.getTaskid();
        if (epics.containsKey(id)) {
            epics.put(id, epic);
           updateEpicStatus(id);
        }
   }
   
   @Override
   public void removeEpicById(int id){
       ArrayList<Integer> subtaskIds = epics.get(id).getAllIdsSubsTaksOfEpic();
       for(int i=0; i< subtaskIds.size(); i++){
           subtasks.remove(subtaskIds.get(i));
       }
       epics.remove(id);
   }
   
   @Override
   public void createEpic(Epic epic) {
    int id = generatorId++;
    if(epics.containsKey(id)){
        return;
    }
    epic.setTaskid(id);
    epics.put(id, epic);
   }
    
   @Override
    public void deleteSubtasksInEpic(Integer epicid){
       ArrayList<Integer> subtaskIds = epics.get(epicid).getAllIdsSubsTaksOfEpic();
       for(int i=0; i< subtaskIds.size(); i++){
           subtasks.remove(subtaskIds.get(i));
       }
       subtaskIds.clear();        
    }
     
     ////////////
    // --- Методы для подзадач -------------------
    @Override
    public ArrayList<Subtask> getAllSubtasks( ) { 
       
        if(subtasks !=null){
            return new ArrayList<>(subtasks.values());
        }else{
            return new ArrayList<>();
        }
        
    }
    
    @Override
    public void deleteAllSubtasks() {
        for(Epic epic: epics.values()){
            epic.getAllIdsSubsTaksOfEpic().clear();
            Epic epic2 = new Epic(epic.getName(), epic.getDescription(), TaskStatus.NEW);
            epic.setTaskid(epic.getTaskid());
            epics.put(epic.getTaskid(), epic2);
        }
        subtasks.clear();
    }
    
    @Override
    public Subtask getSubtaskById(int id) { 
        hist.addHistory(subtasks.get(id));
        return subtasks.get(id);
    }
    
    @Override
    public void createSubtask(Subtask subtask) {
        Epic epic = epics.get(subtask.getEpicId());
        if(epic==null){
            return;
        }
        int id = generatorId++; // Генерируем уникальный ID
        if (subtasks.containsKey(id)) {
            return;
        }
        subtask.setTaskid(id);
        subtasks.put(id, subtask);
        epic.getAllIdsSubsTaksOfEpic().add(id);
        updateEpicStatus(epic.getTaskid());
    }
    
    @Override
    public void updateSubtask(Subtask subTaskItem) {
        int id = subTaskItem.getTaskid();
         if (subtasks.containsKey(id)) {
        subtasks.put(id, subTaskItem);
        }
        
    }
    
    @Override
    public void deleteSubtaskById(Subtask subTaskItem) {
        epics.get(subTaskItem.getEpicId()).getAllIdsSubsTaksOfEpic().remove(subTaskItem.getTaskid());
        updateEpicStatus(subTaskItem.getEpicId());
        subtasks.remove(subTaskItem.getTaskid());
    }
    
    @Override
    public ArrayList<Subtask> getSubtasksOfEpic(int epicId) { 
         Epic epic = epics.get(epicId);
        if (epic == null) {
            return new ArrayList<>();
        } 
        ArrayList<Subtask> result = new ArrayList<>();
        for (Integer subtaskId : epic.getAllIdsSubsTaksOfEpic()) {
            Subtask subtask = subtasks.get(subtaskId);
            if (subtask != null) {
                result.add(subtask);
            }
        }
        return result;
    }
    
    @Override
    public void updateEpicStatus(int epicId) {
        Epic  epicIdCommon =  epics.get(epicId);
    ArrayList<Integer> subtaskIds = epicIdCommon.getAllIdsSubsTaksOfEpic();
    TaskStatus newStatus;
        if (subtaskIds.isEmpty()) {
            newStatus = TaskStatus.NEW;
        } else{
            boolean allNew = true;
            boolean allDone = true;
            for (int id : subtaskIds) {
                Subtask subtask = subtasks.get(id);
                if (subtask != null) {
                    TaskStatus status = subtask.getStatus();
                if (status != TaskStatus.NEW) {
                    allNew = false;
                }
                if (status != TaskStatus.DONE) {
                    allDone = false;
                }
                }
            }
            if (allNew) {
                newStatus = TaskStatus.NEW;
            } else if (allDone) {
               newStatus = TaskStatus.DONE;
            } else {
               newStatus = TaskStatus.IN_PROGRESS;
            }
        }
    Epic updatedEpic = new Epic(epicIdCommon.getName(), epicIdCommon.getDescription(), newStatus,  epicIdCommon.getAllIdsSubsTaksOfEpic());
    updatedEpic.setTaskid(epicId); //.setTaskId(epics.get(epicId).getTaskid());
    epics.put(updatedEpic.getTaskid(), updatedEpic);
  
    }
    
    @Override
    public  List<Task>  getHistoryManager(){
        return hist.getHistory();
    }
    
    
}
