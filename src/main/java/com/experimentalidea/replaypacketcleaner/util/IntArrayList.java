/*
 * Copyright 2025 ExperimentalIdea
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *     http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 * */
package com.experimentalidea.replaypacketcleaner.util;

/// An int array list without the overhead of storing number values inside objects with normal list.
public class IntArrayList implements Cloneable {

    public IntArrayList(int initialCapacity) {
        this.array = new int[initialCapacity];
        this.size = 0;
    }

    public IntArrayList(int[] elements, int additionalInitialCapacity) {
        this.array = new int[elements.length + (Math.max(additionalInitialCapacity, 0))];
        this.size = elements.length;
        System.arraycopy(elements, 0, this.array, 0, elements.length);
    }

    public IntArrayList(int[] elements, double additionalInitialCapacityScale) {
        this(elements, (int) (elements.length * Math.max(elements.length * additionalInitialCapacityScale, elements.length)));
    }

    public IntArrayList(int[] elements) {
        this(elements, 0);
    }

    public IntArrayList() {
        this(16);
    }

    private int[] array;
    private int size;


    private void ensureCapacity(int minCapacity) {
        if ((this.array.length - this.size) < minCapacity) {
            int[] expanded = new int[(int) Math.min(this.array.length * 2L, Integer.MAX_VALUE)];
            System.arraycopy(this.array, 0, expanded, 0, this.size);
            this.array = expanded;
        }
    }

    public int size() {
        return this.size;
    }

    public boolean isEmpty() {
        return this.size == 0;
    }

    public boolean contains(int value) {
        return this.indexOf(value) != -1;
    }

    public int[] toArray() {
        int[] copy = new int[this.size];
        System.arraycopy(this.array, 0, copy, 0, this.size);
        return copy;
    }

    public boolean add(int value) {
        this.ensureCapacity(1);
        this.array[this.size++] = value;
        return true;
    }

    public boolean removeValue(int value) {
        int index = this.indexOf(value);
        if (index == -1) {
            return false;
        }
        this.remove(index);
        return true;
    }

    public boolean addAll(IntArrayList intArrayList) throws UnsupportedOperationException {
        if (this == intArrayList) {
            throw new UnsupportedOperationException("Cannot add an intArrayList's contents to itself.");
        }
        return this.addAll(intArrayList.array);
    }

    public boolean addAll(int[] array) {
        this.ensureCapacity(array.length);
        for (int i = 0; i < array.length; i++) {
            this.add(array[i]);
        }
        return true;
    }

    public void clear() {
        this.size = 0;
    }

    public int get(int index) throws ArrayIndexOutOfBoundsException {
        if (index > (this.size - 1)) {
            throw new ArrayIndexOutOfBoundsException();
        }
        return this.array[index];
    }

    public int set(int index, int value) throws ArrayIndexOutOfBoundsException {
        int previousValue = this.get(index);
        this.array[index] = value;
        return previousValue;
    }

    public void add(int index, int value) throws ArrayIndexOutOfBoundsException {
        this.ensureCapacity(1);
        if (index > (this.size - 1)) {
            throw new ArrayIndexOutOfBoundsException();
        }
        for (int i = this.size; i >= index; i--) {
            this.array[i] = this.array[i - 1];
        }
        this.array[index] = value;
        this.size++;
    }

    public int remove(int index) throws ArrayIndexOutOfBoundsException {
        int value = this.get(index);
        for (int i = index + 1; i < this.size; i++) {
            this.array[i - 1] = this.array[i];
        }
        this.size--;
        return value;
    }

    public int indexOf(int value) {
        for (int i = 0; i < this.size; i++) {
            if (this.array[i] == value) {
                return i;
            }
        }
        return -1;
    }

    public int lastIndexOf(int value) {
        for (int i = this.size - 1; i >= 0; i--) {
            if (this.array[i] == value) {
                return i;
            }
        }
        return -1;
    }


    @Override
    public boolean equals(Object object) {
        if (this == object) {
            return true;
        }
        if (!(object instanceof IntArrayList intArrayList)) {
            return false;
        }
        if (this.size != intArrayList.size) {
            return false;
        }
        for (int i = 0; i < this.size; i++) {
            if (this.array[i] != intArrayList.array[i]) {
                return false;
            }
        }
        return true;
    }

    @Override
    public IntArrayList clone() {
        try {
            IntArrayList clone = (IntArrayList) super.clone();
            clone.array = new int[this.size];
            System.arraycopy(this.array, 0, clone.array, 0, this.size);
            return clone;
        } catch (CloneNotSupportedException e) {
            throw new AssertionError();
        }
    }
}
