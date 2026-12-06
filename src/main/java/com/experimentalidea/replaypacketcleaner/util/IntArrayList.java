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

import java.util.Arrays;

/**
 * An int array list without the overhead of storing number values inside objects.
 */
public class IntArrayList implements Cloneable {

    /**
     * Creates an {@link IntArrayList} with the specified initial capacity.
     *
     * @param initialCapacity The capacity this IntArrayList should be initialized with.
     */
    public IntArrayList(int initialCapacity) {
        this.array = new int[initialCapacity];
        this.size = 0;
    }

    /**
     * Creates an {@link IntArrayList} initialized with the provided array's content and the specified additional capacity.
     *
     * @param elements                  An int[] whose elements will be copied into this new IntArrayList.
     * @param additionalInitialCapacity The additional capacity this IntArrayList should be initialized with beyond the length of the provided array.
     *                                  If a value less than 0 is provided, 0 will be used.
     */
    public IntArrayList(int[] elements, int additionalInitialCapacity) {
        this.array = new int[elements.length + (Math.max(additionalInitialCapacity, 0))];
        this.size = elements.length;
        System.arraycopy(elements, 0, this.array, 0, elements.length);
    }

    /**
     * Creates an {@link IntArrayList} initialized with the provided array's content and the specified scale of additional capacity.
     *
     * @param elements                       An int[] whose elements will be copied into this new IntArrayList.
     * @param additionalInitialCapacityScale The additional capacity scale this IntArrayList should be initialized with beyond the length of the provided array.
     *                                       For example, if the provided array's length is 16, and the scale is 2.0, the internal array will be initialized with an initial capacity of 32.
     *                                       If a value less than 1.0 is provided, 1.0 will be used.
     */
    public IntArrayList(int[] elements, float additionalInitialCapacityScale) {
        this(elements, (int) (elements.length * Math.max(elements.length * additionalInitialCapacityScale, elements.length)));
    }

    /**
     * Creates an {@link IntArrayList} initialized with the provided array's content and initializes the internal array's capacity to that of the provided array's length.
     *
     * @param elements An int[] whose elements will be copied into this new IntArrayList.
     */
    public IntArrayList(int[] elements) {
        this(elements, 0);
    }

    /**
     * Creates an IntArrayList with an initial capacity of 16.
     */
    public IntArrayList() {
        this(16);
    }

    private int[] array;
    private int size;


    /**
     * Ensures the internal array has enough free capacity to store the specified number of elements.
     *
     * @param minCapacity The amount the freely available capacity required from the internal array.
     *                    If necessary, the internal array will grow by a factor of 2 if the required space isn't currently available.
     * @throws OutOfMemoryError If the requested available capacity exceeds Integer.MAX_VALUE - 8. (Assumed maximum array length)
     */
    private void ensureCapacity(int minCapacity) {
        if ((this.array.length - this.size) < minCapacity) {
            if (this.array.length == (Integer.MAX_VALUE - 8) || this.size + minCapacity > (Integer.MAX_VALUE - 8)) {
                throw new OutOfMemoryError("Unable to allocate sufficient space for the requested number of elements. " +
                        "The internal array capacity is already at " + this.array.length + " and cannot grow to fit " + minCapacity + " more element(s).");
            }
            int[] expanded = new int[(int) Math.min(this.array.length * 2L, (Integer.MAX_VALUE - 8))];
            System.arraycopy(this.array, 0, expanded, 0, this.size);
            this.array = expanded;
        }
    }

    /**
     * Gets the size of this list.
     *
     * @return The number of elements.
     */
    public int size() {
        return this.size;
    }

    /**
     * Checks if this list is empty.
     *
     * @return True if this list is empty.
     */
    public boolean isEmpty() {
        return this.size == 0;
    }

    /**
     * Checks if this list contains the specified value.
     *
     * @param value The value to check if it is contained within this list.
     * @return True if this list contains at least one element matching the provided value.
     */
    public boolean contains(int value) {
        return this.indexOf(value) != -1;
    }

    /**
     * Creates a copy of this list's internal array.
     *
     * @return A copy of all the elements currently held by this list.
     */
    public int[] toArray() {
        int[] copy = new int[this.size];
        System.arraycopy(this.array, 0, copy, 0, this.size);
        return copy;
    }

    /**
     * Appends the provided value to this list.
     *
     * @param value The value to be appended to this list.
     * @return Always returns true.
     * @throws OutOfMemoryError If adding a value to this list would exceed Java's array size limit.
     */
    public boolean add(int value) {
        this.ensureCapacity(1);
        this.array[this.size++] = value;
        return true;
    }

    /**
     * Attempts to remove the first element within this list matching the provided value.
     *
     * @param value The value to be removed from this list.
     * @return True if the value was found and removed.
     */
    public boolean removeValue(int value) {
        int index = this.indexOf(value);
        if (index == -1) {
            return false;
        }
        this.remove(index);
        return true;
    }

    /**
     * Removes all elements within this list matching the provided value.
     *
     * @param value The value to be removed from this list.
     * @return The number of instances the provided value was found and removed.
     */
    public int removeAllValues(int value) {
        int removed = 0;
        int index;
        while ((index = this.lastIndexOf(value)) != -1) {
            this.remove(index);
            removed++;
        }
        return removed;
    }

    /**
     * Appends all the values from another {@link IntArrayList} to this list.
     *
     * @param intArrayList The {@link IntArrayList} instance whose contents will be appended to this one.
     * @return Always returns true.
     * @throws UnsupportedOperationException If the provided intArrayList and this {@link IntArrayList} are the same instance.
     * @throws OutOfMemoryError              If adding all the values from the provided list would exceed Java's array size limit within this list.
     */
    public boolean addAll(IntArrayList intArrayList) throws UnsupportedOperationException {
        if (this == intArrayList) {
            throw new UnsupportedOperationException("Cannot add an intArrayList's contents to itself.");
        }
        return this.addAll(intArrayList.array);
    }

    /**
     * Appends all the values within the provided array to this list.
     *
     * @param array The array whose contents will be appended to this list.
     * @return Always returns true.
     * @throws OutOfMemoryError If adding all the values from the provided list would exceed Java's array size limit within this list.
     */
    public boolean addAll(int[] array) {
        this.ensureCapacity(array.length);
        for (int i = 0; i < array.length; i++) {
            this.add(array[i]);
        }
        return true;
    }

    /**
     * Clears all elements from the list.
     * <p>
     * Internally this method just sets the size to 0 which makes all old values in the internal array held by this list inaccessible.
     * This doesn't zero out the internal array at all, so clearing an array always has the same minimal performance cost no mater it's current size.
     */
    public void clear() {
        this.size = 0;
    }

    /**
     * Gets the value at the specified index in the list.
     *
     * @param index The index to get the value from.
     * @return The value at the provided index
     * @throws ArrayIndexOutOfBoundsException If the index specified is greater than/equal to the size of this list or less than 0.
     */
    public int get(int index) throws ArrayIndexOutOfBoundsException {
        if (index >= this.size || index < 0) {
            throw new ArrayIndexOutOfBoundsException();
        }
        return this.array[index];
    }

    /**
     * Sets the value at the specified index in the list to the value provided.
     *
     * @param index The index to set the value at.
     * @param value The value to be set.
     * @return The previous value at the index
     * @throws ArrayIndexOutOfBoundsException If the index specified is greater than/equal to the size of this list or less than 0.
     */
    public int set(int index, int value) throws ArrayIndexOutOfBoundsException {
        int previousValue = this.get(index);
        this.array[index] = value;
        return previousValue;
    }

    /**
     * Adds the value to the specified index in the list and shifts the element and any subsequent elements to the right.
     *
     * @param index The index to insert the value at.
     * @param value The value to be added.
     * @throws ArrayIndexOutOfBoundsException If the index specified is greater than to the size of this list or less than 0.
     */
    public void add(int index, int value) throws ArrayIndexOutOfBoundsException {
        this.ensureCapacity(1);
        if (index > this.size || index < 0) {
            throw new ArrayIndexOutOfBoundsException();
        }
        for (int i = this.size; i >= index; i--) {
            this.array[i] = this.array[i - 1];
        }
        this.array[index] = value;
        this.size++;
    }

    /**
     * Remove the element at the provided index.
     *
     * @param index The value to be removed from this list.
     * @return The value at the index that was removed.
     * @throws ArrayIndexOutOfBoundsException If the index specified is greater than/equal to the size of this list or less than 0.
     */
    public int remove(int index) throws ArrayIndexOutOfBoundsException {
        int value = this.get(index);
        for (int i = index + 1; i < this.size; i++) {
            this.array[i - 1] = this.array[i];
        }
        this.size--;
        return value;
    }


    /**
     * Returns the index of the first element matching the provided value in this list.
     *
     * @param value The value to attempt to find the index of.
     * @return The index of the specified value. Or -1 if this list does not contain a matching value.
     */
    public int indexOf(int value) {
        for (int i = 0; i < this.size; i++) {
            if (this.array[i] == value) {
                return i;
            }
        }
        return -1;
    }

    /**
     * Returns the index of the last element matching the provided value in this list.
     *
     * @param value The value to attempt to find the index of.
     * @return The index of the specified value. Or -1 if this list does not contain a matching value.
     */
    public int lastIndexOf(int value) {
        for (int i = this.size - 1; i >= 0; i--) {
            if (this.array[i] == value) {
                return i;
            }
        }
        return -1;
    }


    /**
     * Compares the specified object with this list.
     * <p>
     * Returns true only if the provided object is and instance of {@link IntArrayList}, is the same size, and the contents of the list are completely identical.
     *
     * @param object The object to compare to.
     * @return True if the specified object is equal to this list.
     */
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

    /**
     * Creates a clone of this {@link IntArrayList} and it's contents.
     *
     * @return An extract copy of this list.
     */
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

    /**
     * Provides a string representation of this list's contents.
     * The list string is contained within <code>"[]"</code> with elements being <code>", "</code> separated.
     * <br> Example:
     * "<code>[14, 43, 68, 1338]</code>"
     * <p>
     * Equivalent to Arrays.toString(intArrayList.toArray())
     *
     * @return A string representation of this list.
     */
    @Override
    public String toString() {
        return Arrays.toString(this.toArray());
    }

}
