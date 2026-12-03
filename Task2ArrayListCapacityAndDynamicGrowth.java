
import java.util.ArrayList;

public class Task2ArrayListCapacityAndDynamicGrowth {

    public static void main(String[] args) {
        System.out.println("================ ЕМУЛЯТОР ВНУТРІШНЬОЇ БУДОВИ ARRAYLIST (ПІД КАПОТОМ) ================");
        var emulator = new CustomArrayCapacityEmulator<String>();
        var raw = new ArrayList<>();
        raw.add("Рядок");
        raw.add(42);
        raw.add(3.14);
        System.out.println("[ІНІЦІАЛІЗАЦІЯ]: Створено CustomArrayCapacityEmulator<String> | size = "
                + emulator.size() + " | capacity = " + emulator.getCapacity());

        System.out.println();
        System.out.println("--- Додавання 35 елементів у список ---");
        for (int i = 1; i <= 35; i++) {
            int capacityBefore = emulator.getCapacity();
            int sizeBefore = emulator.size();

            emulator.add("Block-" + i);

            int capacityAfter = emulator.getCapacity();
            if (capacityAfter != capacityBefore) {
                System.out.println("  ⚡ [GROW #" + emulator.getResizeCount() + "] Переповнення при додаванні "
                        + i + "-го елемента! Ємність: " + capacityBefore + " -> " + capacityAfter
                        + " (System.arraycopy скопіював " + sizeBefore + " ел.)");
            }
        }
        System.out.println("Стан після додавання 35 елементів: size = " + emulator.size()
                + " | capacity = " + emulator.getCapacity()
                + " (Вільний резерв: " + (emulator.getCapacity() - emulator.size()) + " комірок null)");

        System.out.println();
        System.out.println("--- Тестування вставки add(0, 'HEADER') та видалення remove(5) ---");

        int shiftedRight = emulator.size() - 0;
        emulator.add(0, "HEADER");
        System.out.println("  -> Вставлено 'HEADER' на індекс 0 (зсунуто праворуч " + shiftedRight
                + " елементів через System.arraycopy)");

        int removeIndex = 5;
        int shiftedLeft = emulator.size() - removeIndex - 1;
        String removed = emulator.remove(removeIndex);
        System.out.println("  -> Видалено елемент '" + removed + "' з індексу " + removeIndex
                + " (зсунуто ліворуч " + shiftedLeft + " елементів, хвіст занулено для GC)");

        System.out.println("  Поточний стан: size = " + emulator.size()
                + " | capacity = " + emulator.getCapacity()
                + " | Перший: '" + emulator.get(0) + "'"
                + " | Останній: '" + emulator.get(emulator.size() - 1) + "'");
        System.out.println("  Телеметрія: resizeCount = " + emulator.getResizeCount()
                + " | totalElementsCopied = " + emulator.getTotalElementsCopied());

        System.out.println();
        System.out.println("--- Оптимізація пам'яті trimToSize() ---");
        int capacityBeforeTrim = emulator.getCapacity();
        emulator.trimToSize();
        System.out.println("  -> Викликано trimToSize(): буфер Object[" + capacityBeforeTrim
                + "] стиснуто рівно до Object[" + emulator.getCapacity() + "]!");
        System.out.println("  Фінальна телеметрія: size = " + emulator.size()
                + " | capacity = " + emulator.getCapacity()
                + " | Кількість розширень: " + emulator.getResizeCount());
        System.out.println("=====================================================================================");
    }
}
class CustomArrayCapacityEmulator<E> {
    private static final int DEFAULT_CAPACITY = 10;
    private Object[] elementData;
    private int size = 0;
    private int resizeCount = 0;
    private int totalElementsCopied = 0;
    public CustomArrayCapacityEmulator() {
        elementData = new Object[DEFAULT_CAPACITY];
    }
    private void ensureCapacityInternal() {
        if (size == elementData.length) {
            int oldCapacity = elementData.length;
            int newCapacity = oldCapacity + (oldCapacity >> 1);
            if (newCapacity == oldCapacity) {
                newCapacity = oldCapacity + 1;
            }
            Object[] newBuffer = new Object[newCapacity];
            System.arraycopy(elementData, 0, newBuffer, 0, size);
            elementData = newBuffer;
            resizeCount++;
            totalElementsCopied += size;
        }
    }
    public void add(E element) {
        ensureCapacityInternal();
        elementData[size++] = element;
    }
    public void add(int index, E element) {
        if (index < 0 || index > size) {
            throw new IndexOutOfBoundsException("Index: " + index + ", Size: " + size);
        }
        ensureCapacityInternal();
        System.arraycopy(elementData, index, elementData, index + 1, size - index);
        elementData[index] = element;
        size++;
    }
    @SuppressWarnings("unchecked")
    public E remove(int index) {
        checkIndex(index);
        E oldValue = (E) elementData[index];
        int numMoved = size - index - 1;
        if (numMoved > 0) {
            System.arraycopy(elementData, index + 1, elementData, index, numMoved);
        }
        elementData[--size] = null;
        return oldValue;
    }
    @SuppressWarnings("unchecked")
    public E get(int index) {
        checkIndex(index);
        return (E) elementData[index];
    }
    @SuppressWarnings("unchecked")
    public E set(int index, E element) {
        checkIndex(index);
        E oldValue = (E) elementData[index];
        elementData[index] = element;
        return oldValue;
    }
    public int size() {
        return size;
    }
    public int getCapacity() {
        return elementData.length;
    }
    public void trimToSize() {
        if (size < elementData.length) {
            Object[] trimmed = new Object[size];
            System.arraycopy(elementData, 0, trimmed, 0, size);
            elementData = trimmed;
        }
    }
    public int getResizeCount() {
        return resizeCount;
    }
    public int getTotalElementsCopied() {
        return totalElementsCopied;
    }
    private void checkIndex(int index) {
        if (index < 0 || index >= size) {
            throw new IndexOutOfBoundsException("Index: " + index + ", Size: " + size);
        }
    }
}