package com.mybudget.app

import android.app.PendingIntent
import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.content.Context
import android.content.Intent
import android.widget.RemoteViews
import org.json.JSONObject
import java.text.NumberFormat
import java.util.Locale
import kotlin.math.abs

class BudgetWidget : AppWidgetProvider() {
    override fun onUpdate(context: Context, manager: AppWidgetManager, ids: IntArray) {
        update(context, manager, ids)
    }

    companion object {
        private fun fm(v: Double): String {
            val nf = NumberFormat.getNumberInstance(Locale("he", "IL"))
            nf.maximumFractionDigits = 0
            return (if (v < 0) "-" else "") + "₪" + nf.format(abs(v))
        }

        private fun pi(c: Context, a: String?, code: Int): PendingIntent {
            val i = Intent(c, MainActivity::class.java)
                .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_SINGLE_TOP)
            if (a != null) i.putExtra("a", a)
            return PendingIntent.getActivity(c, code, i, PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE)
        }

        fun update(c: Context, m: AppWidgetManager, ids: IntArray) {
            val s = c.getSharedPreferences("w", Context.MODE_PRIVATE).getString("s", null)
            val rv = RemoteViews(c.packageName, R.layout.widget)
            if (s != null) {
                try {
                    val j = JSONObject(s)
                    rv.setTextViewText(R.id.rem, fm(j.getDouble("rem")))
                    rv.setTextViewText(R.id.bal, fm(j.getDouble("bal")))
                    rv.setTextViewText(R.id.cc, fm(j.getDouble("cc")))
                } catch (e: Exception) {
                }
            }
            rv.setOnClickPendingIntent(R.id.root, pi(c, null, 1))
            rv.setOnClickPendingIntent(R.id.add, pi(c, "tx", 2))
            for (id in ids) m.updateAppWidget(id, rv)
        }
    }
}
