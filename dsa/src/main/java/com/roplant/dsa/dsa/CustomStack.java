package com.roplant.dsa.dsa;

public class CustomStack<T> {

    private CustomLinkedList<T> list;

    public CustomStack() {
        this.list = new CustomLinkedList<>();
    }

    public void push(T data) {
        // Add to the "end" (or "top") of the stack
        // For O(1) in a linked list based stack, typically we add to Head.
        // But our CustomLinkedList 'add' is O(N) because it iterates to end.
        // Let's optimize by treating index 0 as TOP.

        // Actually, let's just use our LinkedList. But wait, `add` adds to tail.
        // To behave like a stack efficiently with a generic linked list, we should
        // add/remove from Head.
        // But CustomLinkedList didn't expose addFirst. Let's iterate for now or just
        // append.
        // We will implement push as add-to-front logic here manually if simpler,
        // OR rely on CustomLinkedList. Let's rely on CustomLinkedList for simplicity
        // but note the performance.
        // Actually, let's just stick to adding to the end and removing from the end,
        // treating it like an ArrayList stack.
        // OR, implement addAt(0) logic.

        // Simulating push by adding to index 0 (Head) for O(1) Push/Pop if we had tail
        // pointer.
        // Since we don't, index 0 is best.
        // Wait, CustomLinkedList does not have addFirst.
        // Let's just use `add` (to tail) and `removeAt(size-1)`.
        // While `add` is O(N) without a tail pointer, it is functionally correct for a
        // basic manual implementation.

        list.add(data);
    }

    public T pop() {
        if (isEmpty()) {
            throw new RuntimeException("Stack is empty");
        }
        // Remove the last element
        return list.removeAt(list.size() - 1);
    }

    public T peek() {
        if (isEmpty()) {
            throw new RuntimeException("Stack is empty");
        }
        return list.get(list.size() - 1);
    }

    public boolean isEmpty() {
        return list.size() == 0;
    }

    public int size() {
        return list.size();
    }
}
