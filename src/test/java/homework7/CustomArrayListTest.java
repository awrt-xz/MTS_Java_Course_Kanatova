package homework7;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import java.util.Iterator;
import java.util.NoSuchElementException;

import static org.junit.jupiter.api.Assertions.*;

public class CustomArrayListTest {
  @Test
  void emptyArray() {
    CustomArrayList<Integer> array = new CustomArrayList<>();
    assertTrue(array.isEmpty());
    assertEquals(0, array.size());
  }

  @Test
  void checkGet() {
    CustomArrayList<Integer> array = new CustomArrayList<>();

    array.add(1);
    array.add(2);
    array.add(3);

    assertEquals(3, array.size());
    assertEquals(1, array.get(0));
    assertEquals(2, array.get(1));
    assertEquals(3, array.get(2));

  }

  @Test
  void checkArrayExtension() {
    CustomArrayList<Integer> array = new CustomArrayList<>();
    for (int i = 1; i < 26; ++i) {
      array.add(i);
    }

    for (int i = 1; i < 26; ++i) {
      assertEquals(i, array.get(i - 1));
    }
  }

  @Test
  void checkGetRemoveIllegalIndex() {
    CustomArrayList<Integer> array = new CustomArrayList<>();

    array.add(1);
    array.add(2);
    array.add(3);

    assertThrows(IndexOutOfBoundsException.class, () -> array.get(-1));
    assertThrows(IndexOutOfBoundsException.class, () -> array.get(3));
    assertThrows(IndexOutOfBoundsException.class, () -> array.remove(-1));
    assertThrows(IndexOutOfBoundsException.class, () -> array.remove(3));
  }

  private static CustomArrayList<Integer> creator() {
    CustomArrayList<Integer> array = new CustomArrayList<>();
    for (int i = 0; i < 25; i++) {
      array.add(i + 128);
    }
    return array;
  }

  @ParameterizedTest
  @CsvSource({
      "0, 128",
      "12, 140",
      "24, 152"
  })
  void checkRemoveFirstMiddleLast(int index, int answer) {
    CustomArrayList<Integer> list = creator();
    assertEquals(answer, list.remove(index));
    assertEquals(24, list.size());
  }

  @Test
  void checkAddNull() {
    CustomArrayList<Integer> array = new CustomArrayList<Integer>();
    assertThrows(NullPointerException.class, () -> array.add(null));
  }

  @Test
  void checkIterator() {
    CustomArrayList<Integer> list = new CustomArrayList<>();
    list.add(1);
    list.add(2);
    list.add(3);
    Iterator<Integer> it = list.iterator();
    int expected = 1;
    while (it.hasNext()) {
      int elem = it.next();
      assertEquals(expected, elem);
      expected++;
    }
    assertEquals(4, expected);
  }

  @Test
  void checkNext() {
    CustomArrayList<Integer> list = new CustomArrayList<>();
    list.add(1);
    list.add(2);
    list.add(3);
    Iterator<Integer> it = list.iterator();
    while (it.hasNext()) {
      it.next();
    }
    assertThrows(NoSuchElementException.class, () -> it.next());
  }
}
