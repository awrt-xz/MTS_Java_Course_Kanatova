package homework7;

/**
 * Упорядоченный список с доступом к элементам по индексу.
 *
 * @param <E> тип элементов списка
 */
public interface CustomList<E> extends Iterable<E> {

  /**
   * Добавляет элемент в конец списка.
   *
   * @param element добавляемый элемент
   * @throws NullPointerException если {@code element} равен {@code null}
   */
  void add(E element);

  /**
   * Возвращает элемент по указанному индексу.
   *
   * @param index индекс элемента, начиная с нуля
   * @return элемент с индексом {@code index}
   * @throws IndexOutOfBoundsException если {@code index < 0} или {@code index >= size()}
   */
  E get(int index);

  /**
   * Удаляет элемент по указанному индексу и возвращает его.
   * Элементы после удалённого сдвигаются на одну позицию влево.
   *
   * @param index индекс удаляемого элемента, начиная с нуля
   * @return удалённый элемент
   * @throws IndexOutOfBoundsException если {@code index < 0} или {@code index >= size()}
   */
  E remove(int index);

  /**
   * Возвращает количество элементов в списке.
   *
   * @return количество элементов
   */
  int size();

  /**
   * Проверяет, пуст ли список.
   *
   * @return {@code true}, если в списке нет элементов, иначе {@code false}
   */
  boolean isEmpty();
}