cmake_minimum_required(VERSION 3.22.1)

project("contenttracker")

add_library(
        native-lib
        SHARED
        native-lib.c
)
