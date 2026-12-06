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

import java.util.*;

/**
 * An ArrayList that does not accept inserting null values.
 */
public class NonNullArrayList<E> extends ArrayList<E> {

    /**
     * Creates an empty list that doesn't accept null values with an initial capacity of 10.
     */
    public NonNullArrayList() {
        super();
    }

    /**
     * Creates an empty list that doesn't accept null values with the specified initial capacity.
     *
     * @param initialCapacity The initial capacity of this list.
     * @throws IllegalArgumentException If the initial capacity is less than 0.
     */
    public NonNullArrayList(int initialCapacity) {
        super(initialCapacity);
    }

    /**
     * Creates a list that doesn't accept null values and adds all the provided collection's content to this list.
     *
     * @param c The collection whose elements will be added to this new list
     * @throws NullPointerException If the provided collection is null. Or if any of the provided collection's elements are null.
     */
    public NonNullArrayList(Collection<? extends E> c) {
        super(c);
        for (Object item : c) {
            if (item == null) {
                throw new NullPointerException("Provided collection contains one or more null entries which is not permitted for NonNullArrayList.");
            }
        }
    }


    @Override
    public boolean add(E e) {
        return super.add(Objects.requireNonNull(e, "Null values are not allowed"));
    }

    @Override
    public void add(int index, E element) {
        super.add(index, Objects.requireNonNull(element, "Null values are not allowed"));
    }

    @Override
    public boolean addAll(Collection<? extends E> c) {
        for (E element : c) {
            Objects.requireNonNull(element, "Collection contains a null value");
        }
        return super.addAll(c);
    }

    @Override
    public boolean addAll(int index, Collection<? extends E> c) {
        for (E element : c) {
            Objects.requireNonNull(element, "Collection contains a null value");
        }
        return super.addAll(index, c);
    }

    @Override
    public ListIterator<E> listIterator() {
        return new NonNullListIterator(super.listIterator());
    }

    @Override
    public ListIterator<E> listIterator(int index) {
        return new NonNullListIterator(super.listIterator(index));
    }


    private class NonNullListIterator implements ListIterator<E> {

        public NonNullListIterator(ListIterator<E> target) {
            this.target = target;
        }

        private final ListIterator<E> target;


        // Prevent null entries from being added.
        @Override
        public void add(E e) {
            Objects.requireNonNull(e, "Null values are not allowed");
            this.target.add(e);
        }

        @Override
        public void set(E e) {
            Objects.requireNonNull(e, "Null values are not allowed");
            this.target.set(e);
        }


        // Passthrough all other operations.
        @Override
        public boolean hasNext() {
            return this.target.hasNext();
        }

        @Override
        public E next() {
            return this.target.next();
        }

        @Override
        public boolean hasPrevious() {
            return this.target.hasPrevious();
        }

        @Override
        public E previous() {
            return this.target.previous();
        }

        @Override
        public int nextIndex() {
            return this.target.nextIndex();
        }

        @Override
        public int previousIndex() {
            return this.target.previousIndex();
        }

        @Override
        public void remove() {
            this.target.remove();
        }

    }

}
