package com.yantrasaathi.app

import android.content.Context
import org.json.JSONArray
import org.json.JSONObject

/** Simple on-device persistence (SharedPreferences + JSON). No data leaves the phone. */
class Store(context: Context) {
    private val prefs = context.getSharedPreferences("yantrasaathi", Context.MODE_PRIVATE)

    var language: String
        get() = prefs.getString("lang", "kn") ?: "kn"
        set(v) = prefs.edit().putString("lang", v).apply()

    fun loadFarmer(): Farmer? {
        val s = prefs.getString("farmer", null) ?: return null
        return runCatching {
            val o = JSONObject(s)
            Farmer(
                name = o.getString("name"),
                mobile = o.getString("mobile"),
                aadhaarLast4 = o.getString("aadhaarLast4"),
                fruitsId = o.getString("fruitsId"),
                district = o.getString("district"),
                taluk = o.optString("taluk"),
                landHectares = o.getDouble("land"),
                socialCategory = SocialCategory.valueOf(o.getString("social")),
                gender = Gender.valueOf(o.getString("gender")),
                fpoMember = o.getBoolean("fpo"),
                annualIncome = o.getInt("income")
            )
        }.getOrNull()
    }

    fun saveFarmer(f: Farmer?) {
        if (f == null) { prefs.edit().remove("farmer").apply(); return }
        val o = JSONObject()
            .put("name", f.name).put("mobile", f.mobile).put("aadhaarLast4", f.aadhaarLast4)
            .put("fruitsId", f.fruitsId).put("district", f.district).put("taluk", f.taluk)
            .put("land", f.landHectares).put("social", f.socialCategory.name)
            .put("gender", f.gender.name).put("fpo", f.fpoMember).put("income", f.annualIncome)
        prefs.edit().putString("farmer", o.toString()).apply()
    }

    fun loadBookings(): List<Booking> {
        val s = prefs.getString("bookings", null) ?: return emptyList()
        return runCatching {
            val arr = JSONArray(s)
            (0 until arr.length()).map { i ->
                val o = arr.getJSONObject(i)
                val q = o.getJSONObject("quote")
                val notesArr = q.getJSONArray("notes")
                Booking(
                    id = o.getString("id"),
                    machineId = o.getString("machineId"),
                    chcId = o.getString("chcId"),
                    date = o.getString("date"),
                    acres = o.getDouble("acres"),
                    doorstep = o.getBoolean("doorstep"),
                    quote = Quote(
                        q.getInt("base"), q.getInt("tier"), q.getInt("rebate"), q.getInt("fpo"),
                        q.getInt("delivery"), q.getInt("total"),
                        (0 until notesArr.length()).map { notesArr.getString(it) }
                    ),
                    status = BookingStatus.valueOf(o.getString("status")),
                    rating = o.optInt("rating", 0),
                    createdAt = o.optLong("createdAt", 0L)
                )
            }
        }.getOrDefault(emptyList())
    }

    fun saveBookings(list: List<Booking>) {
        val arr = JSONArray()
        list.forEach { b ->
            val notes = JSONArray().apply { b.quote.notes.forEach { put(it) } }
            val q = JSONObject()
                .put("base", b.quote.base).put("tier", b.quote.tierAdjustment)
                .put("rebate", b.quote.rebate).put("fpo", b.quote.fpoDiscount)
                .put("delivery", b.quote.deliveryCharge).put("total", b.quote.total)
                .put("notes", notes)
            arr.put(
                JSONObject()
                    .put("id", b.id).put("machineId", b.machineId).put("chcId", b.chcId)
                    .put("date", b.date).put("acres", b.acres).put("doorstep", b.doorstep)
                    .put("quote", q).put("status", b.status.name).put("rating", b.rating)
                    .put("createdAt", b.createdAt)
            )
        }
        prefs.edit().putString("bookings", arr.toString()).apply()
    }
}
