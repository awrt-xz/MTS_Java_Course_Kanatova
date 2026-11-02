package homework7;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.LinkedList;
import java.util.List;
import java.util.function.Supplier;


/**
 * Эксперимент по сравнению производительности {@link ArrayList} и {@link LinkedList}.
 * <p>
 * Для каждой коллекции измеряются шесть сценариев на {@value #N} элементах:
 * добавление в конец, в начало и в середину, последовательный доступ по индексу,
 * удаление из начала и из конца.
 * <p>
 * Перед замерами выполняется {@value #WARMUP_RUNS} прогревочных запусков, затем
 * {@value #MEASURE_RUNS} замеров через {@link System#nanoTime()}; в таблицу попадает медиана.
 * Каждый запуск работает со свежей коллекцией, подготовка данных в замер не входит.
 * Результаты операций накапливаются в контрольную сумму, чтобы JIT не удалил код.
 */
public class CollectionPerformanceExperiment {
  private static final int N = 10_000;
  private static final int WARMUP_RUNS = 10;
  private static final int MEASURE_RUNS = 11;
  private static long checksum;

  private static long median(long[] times) {
    long[] copyTimes = Arrays.copyOf(times, times.length);
    Arrays.sort(copyTimes);
    return copyTimes[copyTimes.length / 2];
  }

  interface ListOperation {
    long controlSum(List<Integer> list);
  }

  private static List<Integer> creator(List<Integer> list) {
    for (int i = 0; i < N; ++i) {
      list.add(i);
    }
    return list;
  }

  private static long measureSeries(Supplier<List<Integer>> factory, ListOperation operation) {
    for (int i = 0; i < WARMUP_RUNS; i++) {
      List<Integer> list = factory.get();
      long result = operation.controlSum(list);
      checksum += result;
    }
    long[] times = new long[MEASURE_RUNS];
    for (int i = 0; i < MEASURE_RUNS; i++) {
      List<Integer> list = factory.get();
      long start = System.nanoTime();
      long result = operation.controlSum(list);
      long finish = System.nanoTime();
      times[i] = finish - start;
      checksum += result;
    }
    return median(times);
  }

  private static long addToEnd(List<Integer> list) {
    for (int i = 0; i < N; ++i) {
      list.add(i);
    }
    return list.size();
  }

  private static long addToBegin(List<Integer> list) {
    for (int i = 0; i < N; ++i) {
      list.add(0, i);
    }
    return list.size();
  }

  private static long addToMid(List<Integer> list) {
    for (int i = 0; i < N; ++i) {
      list.add(list.size() / 2, i);
    }
    return list.size();
  }

  private static long getAll(List<Integer> list) {
    long sum = 0;
    for (int i = 0; i < N; ++i) {
      sum += list.get(i);
    }
    return sum;
  }

  private static long removeFromFirst(List<Integer> list) {
    long sum = 0;
    while (list.size() > 0) {
      sum += list.remove(0);
    }
    return sum;
  }

  private static long removeFromLast(List<Integer> list) {
    long sum = 0;
    for (int i = list.size() - 1; i >= 0; i--) {
      sum += list.remove(i);
    }
    return sum;
  }

  private static void measurePrint(String nameOperation, ListOperation operation, Supplier<List<Integer>> arrayListFactory, Supplier<List<Integer>> linkedListFactory){
    long arrayListResult = measureSeries(arrayListFactory, operation) / 1000;
    long linkedListResult = measureSeries(linkedListFactory, operation) / 1000;
    System.out.printf("%-55s %8d %18d %18d%n", nameOperation, N, arrayListResult, linkedListResult);
  }

  /**
   * Запускает все сценарии и печатает таблицу результатов в микросекундах,
   * а затем контрольную сумму.
   *
   * @param args аргументы командной строки, не используются
   */
  public static void main(String[] args) {
    System.out.printf("%-55s %8s %18s %18s%n", "Операция", "N", "ArrayList, мкс", "LinkedList, мкс");
    measurePrint("Добавление элементов в конец списка", CollectionPerformanceExperiment::addToEnd, ArrayList::new, LinkedList::new);
    measurePrint("Добавление элементов в начало списка", CollectionPerformanceExperiment::addToBegin, ArrayList::new, LinkedList::new);
    measurePrint("Добавление элементов в середину списка", CollectionPerformanceExperiment::addToMid, ArrayList::new, LinkedList::new);

    Supplier<List<Integer>> arrayListFactory = () -> creator(new ArrayList<Integer>());
    Supplier<List<Integer>> linkedListFactory = () -> creator(new LinkedList<Integer>());

    measurePrint("Последовательный доступ по индексу ко всем элементам", CollectionPerformanceExperiment::getAll, arrayListFactory, linkedListFactory);
    measurePrint("Удаление элементов из начала списка", CollectionPerformanceExperiment::removeFromFirst, arrayListFactory, linkedListFactory);
    measurePrint("Удаление элементов из конца списка", CollectionPerformanceExperiment::removeFromLast, arrayListFactory, linkedListFactory);

    System.out.println("Контрольная сумма: " + checksum);

  }
}
