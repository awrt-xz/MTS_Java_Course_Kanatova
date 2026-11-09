package homework7;

import java.util.Arrays;
import java.util.Iterator;
import java.util.NoSuchElementException;

/**
 * Список на основе массива, ёмкость которого увеличивается автоматически.
 * <p>
 * Начальная ёмкость по умолчанию равна 10. При заполнении массива
 * ёмкость увеличивается в 1.5 раза. Элементы {@code null} не допускаются.
 *
 * @param <E> тип элементов списка
 */
public class CustomArrayList<E> implements CustomList<E> {
  private Object[] storage;
  private int size;
  private int capacity;
  private static final int DEFAULT_CAPACITY = 10;

  /**
   * Создаёт пустой список с указанной начальной ёмкостью.
   *
   * @param capacity начальная ёмкость
   * @throws IllegalArgumentException если {@code capacity} отрицательна
   */
  public CustomArrayList(int capacity) {
    if (capacity < 0) {
      throw new IllegalArgumentException("Начальная емкость не может быть отрицательной!");
    }
    storage = new Object[capacity];
    this.capacity = capacity;
  }

  /**
   * Создаёт пустой список с ёмкостью по умолчанию (10).
   */
  public CustomArrayList() {
    this(DEFAULT_CAPACITY);
  }

  private int calcCapacity(int oldCapacity) {
    return Math.max((int) Math.ceil(oldCapacity * 1.5), 1);
  }

  private void checkIndex(int index) {
    if (index < 0 || index >= size) {
      throw new IndexOutOfBoundsException("Выход за границы списка! Index: " + index + " Size: " + size);
    }
  }

  /** {@inheritDoc} */
  @Override
  public void add(E element) {
    if (element == null) {
      throw new NullPointerException("Элемент не может быть null!");
    }
    if (size + 1 > capacity) {
      int newCapacity = calcCapacity(capacity);
      storage = Arrays.copyOf(storage, newCapacity);
      capacity = newCapacity;
    }
    storage[size] = element;
    size++;
  }

  /** {@inheritDoc} */
  @Override
  @SuppressWarnings("unchecked")
  public E get(int index) {
    checkIndex(index);
    return (E) storage[index];
  }

  /** {@inheritDoc} */
  @Override
  @SuppressWarnings("unchecked")
  public E remove(int index) {
    checkIndex(index);
    E removed = (E) storage[index];
    System.arraycopy(storage, index + 1, storage, index, size - index - 1);
    size = size - 1;
    storage[size] = null;
    return removed;
  }

  /** {@inheritDoc} */
  @Override
  public int size() {
    return size;
  }

  /** {@inheritDoc} */
  @Override
  public boolean isEmpty() {
    return size == 0;
  }

  private class Itr implements Iterator<E> {
    private int indexNext;
    @Override
    public boolean hasNext() {
      return indexNext < size;
    }

    @Override
    @SuppressWarnings("unchecked")
    public E next() {
      if (!hasNext()) {
        throw new NoSuchElementException("Нет следующего элемента!");
      }
      return (E) storage[indexNext++];
    }
  }

  /**
   * {@inheritDoc}
   * <p>
   * Итератор не поддерживает {@code remove()}.
   */
  @Override
  public Iterator<E> iterator() {
    return new Itr();
  }
}
