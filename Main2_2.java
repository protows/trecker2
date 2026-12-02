package trecker.v2_2;
import java.util.ArrayList;
//https://github.com/practicetasks/java-task-tracker-2
public class Main2_2 {
    public static void main(String[] args) {
        ITaskManager manager = Managers.getDefault();
        
       //IHistoryManager managerHistory = Managers.getDefaultHistory();
        
        System.out.println("Пустые задачи: ");
        printAll(manager);

        Task practice = new Task("Практика", "Работа над трекером");
        Task lecture = new Task("Лекция", "Повторить наследование");

        manager.createTask(practice); 
        manager.createTask(lecture);

        Epic move = new Epic("Переезд", "Подготовить переезд");
        Epic study = new Epic("Учёба", "Изучить Java");

        manager.createEpic(move);
        manager.createEpic(study);

        Subtask boxes = new Subtask("Коробки", "Упаковать вещи", move.getTaskid());
        Subtask transport = new Subtask("Машина", "Заказать авто", move.getTaskid());
        Subtask oop = new Subtask("ООП", "Решить упражнения", study.getTaskid());

        manager.createSubtask(boxes);
        manager.createSubtask(transport);
        manager.createSubtask(oop);

        System.out.println("\nПосле создания:");
        printAll(manager);

        System.out.println("Детей переезда: " + manager.getSubtasksOfEpic(move.getTaskid()).size());
        System.out.println("Детей учёбы: " + manager.getSubtasksOfEpic(study.getTaskid()).size());

        Task updatedPractice = new Task(practice.getName(), practice.getDescription(), TaskStatus.IN_PROGRESS);
        updatedPractice.setTaskid(practice.getTaskid());
        manager.updateTask(updatedPractice);

        Subtask updatedBoxes = new Subtask(boxes.getName(), boxes.getDescription(), TaskStatus.DONE, boxes.getEpicId());
        updatedBoxes.setTaskid(boxes.getTaskid());
        manager.updateSubtask(updatedBoxes);

        Subtask updatedOop = new Subtask(oop.getName(), oop.getDescription(), TaskStatus.DONE, oop.getEpicId());
        updatedOop.setTaskid(oop.getTaskid());
        manager.updateSubtask(updatedOop);

        System.out.println("\nПосле первых обновлений:");
        printAll(manager);

        System.out.println("Переезд: " + manager.getEpicById(move.getTaskid()).getStatus());
        System.out.println("Учёба: " + manager.getEpicById(study.getTaskid()).getStatus());

        Subtask updatedTransport = new Subtask(transport.getName(), transport.getDescription(), TaskStatus.DONE, transport.getEpicId());
        updatedTransport.setTaskid(transport.getTaskid());
        manager.updateSubtask(updatedTransport);

        System.out.println("\nВсе шаги переезда выполнены: " + manager.getEpicById(move.getTaskid()).getStatus());

        Epic renamed = new Epic("Переезд в квартиру", "Уточнённый план", TaskStatus.NEW, new ArrayList<>());
        renamed.setTaskid(move.getTaskid());
        manager.updateEpic(renamed);

        System.out.println("После переименования: " + manager.getEpicById(move.getTaskid()));
        System.out.println("ID детей переезда: " + manager.getEpicById(move.getTaskid()).getAllIdsSubsTaksOfEpic());

        manager.deleteTaskById(lecture.getTaskid());
        manager.removeEpicById(study.getTaskid());

        System.out.println("\nПосле удаления:");
        printAll(manager);

        System.out.println("Удалённая лекция: " + manager.getTaskById(lecture.getTaskid()));
        System.out.println("Удалённая подзадача ООП: " + manager.getSubtaskById(oop.getTaskid()));

        System.out.println("Количество: " + manager.getAllTasks().size() + "/"
                + manager.getAllEpics().size() + "/" + manager.getAllSubtasks().size());

        manager.deleteAllSubtasks();
        System.out.println("После очистки подзадач:");
        printAll(manager);

        System.out.println("Пустой переезд: " + manager.getEpicById(move.getTaskid()).getStatus());
        System.out.println("Его ID детей: " + manager.getEpicById(move.getTaskid()).getAllIdsSubsTaksOfEpic());

        manager.removeAllEpics();
        System.out.println("После очистки эпиков:");
        printAll(manager);

        System.out.println("Удалённый переезд: " + manager.getEpicById(move.getTaskid()));

        System.out.println("Итог: " + manager.getAllTasks().size() + "/"
                + manager.getAllEpics().size() + "/" + manager.getAllSubtasks().size());
        
        //manager.getDefaultHistory();
        //InMemoryTaskManager.getHistoryManager();
       System.out.println("Итог history : " +  manager.getHistoryManager());


    }
    private static void printAll(ITaskManager manager) {
        System.out.println("Задачи: " + manager.getAllTasks());
        System.out.println("Эпики: " + manager.getAllEpics());
        System.out.println("Подзадачи: " + manager.getAllSubtasks());
//        System.out.println("получить источри: " + managerHistory  .getHistory());
    }
}
