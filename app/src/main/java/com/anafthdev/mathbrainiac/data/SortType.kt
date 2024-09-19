package com.anafthdev.mathbrainiac.data

enum class SortType {
   ASCENDING,
   DESCENDING;

   val sqlQuery: String
      get() = when (this) {
         ASCENDING -> "ASC"
         DESCENDING -> "DESC"
      }
}
