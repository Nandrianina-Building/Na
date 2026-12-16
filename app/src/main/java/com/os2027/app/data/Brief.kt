package com.os2027.app.data

import com.os2027.app.util.D

data class BriefLine(val kind: String, val text: String, val urgent: Boolean = false)

/** Calcule ce qui mérite l'attention aujourd'hui. Utilisé par le briefing quotidien et par les notifications. */
fun computeBrief(
    today: Long,
    tasks: List<TaskEntity>,
    events: List<EventEntity>,
    goals: List<GoalEntity>,
    items: List<ItemEntity>,
    docs: List<DocEntity>,
    logs: List<HabitLogEntity>
): List<BriefLine> {
    val out = ArrayList<BriefLine>()
    tasks.filter { !it.done && it.dueDay != null && it.dueDay <= today }
        .sortedBy { it.dueDay }
        .forEach { out.add(BriefLine("Tâche", it.title, it.dueDay != null && it.dueDay < today)) }
    events.filter { it.day == today || it.day == today + 1 }.forEach {
        val whenText = if (it.day == today) "aujourd'hui" else "demain"
        val time = it.startMin?.let { m -> " à " + D.minutesToText(m) } ?: ""
        out.add(BriefLine("Événement", it.title + " — " + whenText + time))
    }
    val today0 = D.date(today)
    for (i in items) {
        val d = i.day
        val e = i.endDay
        when (i.module) {
            "contacts" -> if (d != null) {
                val b = D.date(d)
                for (k in 0..7) {
                    val t = today0.plusDays(k.toLong())
                    if (t.monthValue == b.monthValue && t.dayOfMonth == b.dayOfMonth) {
                        out.add(BriefLine("Anniversaire", i.title + if (k == 0) " — aujourd'hui" else " — dans $k j", k == 0))
                    }
                }
            }
            "home", "digital", "travel" -> if (d != null && d in today..(today + 7)) {
                out.add(BriefLine(if (i.module == "travel") "Voyage" else "Échéance", i.title + " — " + D.rel(d, "dd/MM"), d == today))
            }
            "assets" -> if (e != null && e in today..(today + 30)) out.add(BriefLine("Garantie", i.title + " expire dans ${e - today} j"))
            "career" -> if (e != null && e in today..(today + 3)) out.add(BriefLine("Relance", i.title + " — " + D.rel(e, "dd/MM"), e == today))
            "fortytwo" -> if (e != null && e in today..(today + 7)) out.add(BriefLine("Échéance 42", i.title + " — " + D.rel(e, "dd/MM"), e == today))
            "health" -> if (d != null && d in today..(today + 2)) out.add(BriefLine("Santé", i.title + " — " + D.rel(d, "dd/MM")))
        }
    }
    docs.forEach {
        val e = it.expiryDay
        if (e != null && e <= today + 30) {
            out.add(BriefLine("Document", it.title + if (e < today) " — expiré" else " expire dans ${e - today} j", e <= today))
        }
    }
    val done = logs.filter { it.day == today }.map { it.itemId }.toSet()
    items.filter { it.module == "habits" && it.category != "Hebdomadaire" && it.id !in done }
        .forEach { out.add(BriefLine("Habitude", it.title)) }
    goals.filter { it.status == 0 && it.priority == 2 }.forEach { out.add(BriefLine("Objectif", it.title + " — ${it.progress} %")) }
    return out
}
