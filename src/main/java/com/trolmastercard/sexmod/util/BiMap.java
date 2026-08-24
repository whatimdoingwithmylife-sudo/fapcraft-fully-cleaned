package com.trolmastercard.sexmod.util;

import java.util.HashMap;
import java.util.Set;
import java.util.Map.Entry;

public class BiMap<K, V> {
   private final HashMap<K, V> forwardMap = new HashMap<>();
   private final HashMap<V, K> reverseMap = new HashMap<>();

   public void put(K k, V v) {
      Object object = this.forwardMap.put((K)k, (V)v);
      this.reverseMap.remove(object);
      this.reverseMap.put((V)v, (K)k);
   }

   public V getValue(K k) {
      return this.forwardMap.get(k);
   }

   public K getKey(V v) {
      return this.reverseMap.get(v);
   }

   public int size() {
      return this.forwardMap.size();
   }

   public void remove(K k) {
      Object object = this.forwardMap.get(k);

      if (object != null) {
         this.forwardMap.remove(k);
         this.reverseMap.remove(object);
      }

   }

   public Set<Entry<K, V>> entrySet() {
      return this.forwardMap.entrySet();
   }

   public Set<K> keySet() {
      return this.forwardMap.keySet();
   }

   public Set<V> values() {
      return this.reverseMap.keySet();
   }

   public void clear() {
      this.reverseMap.clear();
      this.forwardMap.clear();
   }

}
