package Structures;

import Models.User;
import java.util.ArrayList;
import java.util.List;

public class UserHashMap {

    public static class Entry {
        public String key;
        public User value;
        public Entry next;

        public Entry(String key, User value, Entry next) {
            this.key = key;
            this.value = value;
            this.next = next;
        }
    }

    private Entry[] buckets;
    private int capacity;
    private int size;
    private double loadFactor;

    public UserHashMap() {
        this(16, 0.75);
    }

    public UserHashMap(int initialCapacity, double loadFactor) {
        this.capacity = Math.max(4, initialCapacity);
        this.loadFactor = (loadFactor > 0 && loadFactor < 1.0) ? loadFactor : 0.75;
        this.buckets = new Entry[this.capacity];
        this.size = 0;
    }

    public int getCapacity() {
        return capacity;
    }

    public void setCapacity(int capacity) {
        if (capacity > 0 && capacity != this.capacity) {
            resize(capacity);
        }
    }

    public int getSize() {
        return size;
    }

    public void setSize(int size) {
        this.size = size;
    }

    public double getLoadFactor() {
        return loadFactor;
    }

    public void setLoadFactor(double loadFactor) {
        if (loadFactor > 0 && loadFactor < 1.0) {
            this.loadFactor = loadFactor;
        }
    }

    public int hashFunction(String key) {
        if (key == null) return 0;
        int hash = 0;
        for (int i = 0; i < key.length(); i++) {
            hash = 31 * hash + key.charAt(i);
        }
        return (hash & 0x7fffffff) % capacity;
    }

    public void put(String key, User value) {
        if (key == null) {
            throw new IllegalArgumentException("Key cannot be null");
        }
        if ((double) (size + 1) / capacity >= loadFactor) {
            resize(capacity * 2);
        }

        int index = hashFunction(key);
        Entry current = buckets[index];
        while (current != null) {
            if (current.key.equals(key)) {
                current.value = value;
                return;
            }
            current = current.next;
        }

        buckets[index] = new Entry(key, value, buckets[index]);
        size++;
    }

    public User get(String key) {
        if (key == null) return null;
        int index = hashFunction(key);
        Entry current = buckets[index];
        while (current != null) {
            if (current.key.equals(key)) {
                return current.value;
            }
            current = current.next;
        }
        return null;
    }

    public User remove(String key) {
        if (key == null) return null;
        int index = hashFunction(key);
        Entry current = buckets[index];
        Entry previous = null;

        while (current != null) {
            if (current.key.equals(key)) {
                if (previous == null) {
                    buckets[index] = current.next;
                } else {
                    previous.next = current.next;
                }
                size--;
                return current.value;
            }
            previous = current;
            current = current.next;
        }
        return null;
    }

    public boolean containsKey(String key) {
        return get(key) != null;
    }

    public List<User> values() {
        List<User> allUsers = new ArrayList<>(size);
        for (int i = 0; i < capacity; i++) {
            Entry current = buckets[i];
            while (current != null) {
                allUsers.add(current.value);
                current = current.next;
            }
        }
        return allUsers;
    }

    public void resize(int newCapacity) {
        if (newCapacity < 4) return;
        Entry[] oldBuckets = this.buckets;
        int oldCapacity = this.capacity;

        this.capacity = newCapacity;
        this.buckets = new Entry[newCapacity];
        this.size = 0;

        for (int i = 0; i < oldCapacity; i++) {
            Entry current = oldBuckets[i];
            while (current != null) {
                put(current.key, current.value);
                current = current.next;
            }
        }
    }
}