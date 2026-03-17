package com.example.mynotes.data.mockdata

import com.example.mynotes.domain.model.Note
import com.example.mynotes.domain.model.Task

val noteMockData = listOf(
    Note(1, "hey", "Just testing out notes layout content", 12243L),
    Note(2, "hey", "Just testing out notes layout content", 13243L),
    Note(
        14,
        "hey",
        "Just testing out ankndfo na a ifnlkdn faoin faodnfoani faokfnao infioafo afoin asofiai ofnaoi fnaio fa foaifna foaf af notes layout content",
        21243L
    ),
    Note(3, "hey", "Just testing out notes layout content", 14243L),
    Note(
        4,
        "hey",
        "Just Just testing out notes layout contentJust testing out notes layout contentJust testing out notes layout contenttesting out notes layout content",
        15243L
    ),
    Note(5, "hey", "Just  testing out notes layout content", 16243L),
    Note(6, "hey", "Just testing out notes layout content", 17243L),
    Note(7, "hey", "Just testing out notes layout content", 18243L),
    Note(8, "hey", "Just testing out notes layout content", 19243L),
    Note(9, "hey", "Just testing out notes layout content", 21243L),
    Note(10, "hey", "Just testing out notes layout content", 21243L),
    Note(11, "hey", "Just testing out notes layout content", 21243L),
    Note(12, "hey", "Just testing out notes layout content", 21243L),
    Note(13, "hey", "Just testing out notes layout content", 21243L),
)

val taskMockData = listOf(
    Task(5, "Just  testing out notes layout content", false, 16243L),
    Task(6, "Just testing out notes layout content", true, 17243L),
    Task(6, "Just testing out notes layout content", true, 17243L),
    Task(6, "Just testing out notes layout content", true, 17243L),
    Task(6, "Just testing out notes layout content", true, 17243L),
    Task(6, "Just testing out notes layout content", true, 17243L),
    Task(6, "Just testing out notes layout content", true, 17243L),
    Task(7, "Just testing out notes layout content", false, 18243L),
    Task(8, "Just testing out notes layout content", false, 19243L),
    Task(8, "Just testing out notes layout content", false, 19243L),
    Task(8, "Just testing out notes layout content", false, 19243L),
    Task(8, "Just testing out notes layout content", false, 19243L),
    Task(9, "Just testing out notes layout content", false, 21243L),
    Task(10, "Just testing out notes layout content", false, 21243L),
    Task(11, "Just testing out notes layout content", false, 21243L),
    Task(12, "Just testing out notes layout content", false, 21243L),
    Task(13, "Just testing out notes layout content", false, 21243L)
)

fun generateLorem(words: Int): String {
    val base = "Lorem ipsum dolor sit amet, consectetur adipiscing elit. Sed do eiusmod tempor incididunt" +
            " ut labore et dolore magna aliqua. Ut enim ad minim veniam, quis nostrud exercitation ullamco " +
            "laboris nisi ut aliquip ex ea commodo consequat. Duis aute irure dolor in reprehenderit in " +
            "voluptate velit esse cillum dolore eu fugiat nulla pariatur."
    val wordList = base.split(" ")
    return List(words) { wordList[it % wordList.size] }.joinToString(" ")
}
