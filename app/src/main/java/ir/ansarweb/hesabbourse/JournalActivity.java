
package ir.ansarweb.hesabbourse;

import android.app.Activity;
import android.app.AlertDialog;
import android.database.Cursor;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;

public class JournalActivity extends Activity {

    private DatabaseHelper transactionsDb;
    private JournalDatabaseHelper journalDb;
    private LinearLayout list;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        transactionsDb = new DatabaseHelper(this);
        journalDb = new JournalDatabaseHelper(this);

        buildScreen();
    }

    private void buildScreen() {

        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setPadding(24, 24, 24, 24);

        TextView title = new TextView(this);
        title.setText("📓 ژورنال معاملات");
        title.setTextSize(25);
        title.setPadding(0, 8, 0, 8);
        root.addView(title);

        TextView hint = new TextView(this);
        hint.setText("معامله را انتخاب کن و دلیل ورود، هدف، حد ضرر و تجربه‌ات را ثبت کن. اطلاعات حسابداری تغییر نمی‌کند.");
        hint.setTextSize(14);
        hint.setPadding(0, 0, 0, 16);
        root.addView(hint);

        Button back = new Button(this);
        back.setText("⬅️ بازگشت");
        back.setOnClickListener(v -> finish());
        root.addView(back);

        ScrollView scroll = new ScrollView(this);

        list = new LinearLayout(this);
        list.setOrientation(LinearLayout.VERTICAL);

        scroll.addView(list);

        root.addView(scroll, new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                0, 1));

        setContentView(root);

        loadTrades();
    }

    private void loadTrades() {

        list.removeAllViews();

        Cursor c = transactionsDb.getAllTransactions();
        int shown = 0;

        try {
            int idCol = c.getColumnIndex("id");
            int typeCol = c.getColumnIndex("type");
            int assetCol = c.getColumnIndex("asset_type");
            int symbolCol = c.getColumnIndex("symbol");
            int qtyCol = c.getColumnIndex("quantity");
            int priceCol = c.getColumnIndex("price");
            int portfolioCol = c.getColumnIndex("portfolio");
            int dateCol = c.getColumnIndex("date_shamsi");

            while (c.moveToNext()) {

                String type = c.getString(typeCol);
                String asset = assetCol >= 0
                        ? c.getString(assetCol) : "STOCK";

                if (!("BUY".equalsIgnoreCase(type)
                        || "SELL".equalsIgnoreCase(type))) {
                    continue;
                }

                if (asset != null
                        && !"STOCK".equalsIgnoreCase(asset)) {
                    continue;
                }

                long id = c.getLong(idCol);
                String symbol = c.getString(symbolCol);
                String date = dateCol >= 0
                        ? c.getString(dateCol) : "";
                String portfolio = portfolioCol >= 0
                        ? c.getString(portfolioCol) : "";

                double qty = c.getDouble(qtyCol);
                double price = c.getDouble(priceCol);

                boolean saved = journalDb.hasNote(id);

                Button item = new Button(this);

                String typeFa = "BUY".equalsIgnoreCase(type)
                        ? "خرید" : "فروش";

                item.setText(
                        (saved ? "✅ " : "📝 ") +
                        typeFa + " " + symbol +
                        "\n" + date +
                        " | تعداد: " + qty +
                        " | قیمت: " + price +
                        "\nسبد: " + portfolio
                );

                item.setAllCaps(false);

                item.setOnClickListener(v ->
                        openEditor(id, typeFa, symbol, date,
                                qty, price, portfolio));

                list.addView(item);
                shown++;
            }

        } finally {
            c.close();
        }

        if (shown == 0) {

            TextView empty = new TextView(this);
            empty.setText(
                    "هنوز معامله خرید یا فروش سهامی برای ثبت در ژورنال وجود ندارد."
            );
            empty.setTextSize(16);
            empty.setPadding(0, 24, 0, 0);

            list.addView(empty);
        }
    }

    private void openEditor(
            long transactionId,
            String type,
            String symbol,
            String date,
            double quantity,
            double price,
            String portfolio) {

        LinearLayout form = new LinearLayout(this);
        form.setOrientation(LinearLayout.VERTICAL);
        form.setPadding(8, 8, 8, 8);

        TextView info = new TextView(this);

        info.setText(
                type + " " + symbol +
                " | " + date +
                "\nتعداد: " + quantity +
                " | قیمت: " + price +
                "\nسبد: " + portfolio
        );

        info.setTextSize(15);
        form.addView(info);

        EditText plan =
                field("چرا وارد این معامله شدم؟ / برنامه معامله");

        EditText target = field("قیمت هدف");

        EditText stop = field("حد ضرر");

        EditText emotion =
                field("احساس هنگام معامله (ترس، طمع، آرامش و...)");

        EditText mistake =
                field("اشتباه یا نکته منفی");

        EditText lesson =
                field("نتیجه و درسی که گرفتم");

        form.addView(plan);
        form.addView(target);
        form.addView(stop);
        form.addView(emotion);
        form.addView(mistake);
        form.addView(lesson);

        Cursor old = journalDb.getNote(transactionId);

        try {
            if (old.moveToFirst()) {

                plan.setText(old.getString(
                        old.getColumnIndexOrThrow("plan")));

                target.setText(old.getString(
                        old.getColumnIndexOrThrow("target_price")));

                stop.setText(old.getString(
                        old.getColumnIndexOrThrow("stop_loss")));

                emotion.setText(old.getString(
                        old.getColumnIndexOrThrow("emotion")));

                mistake.setText(old.getString(
                        old.getColumnIndexOrThrow("mistake")));

                lesson.setText(old.getString(
                        old.getColumnIndexOrThrow("lesson")));
            }

        } finally {
            old.close();
        }

        ScrollView scroll = new ScrollView(this);
        scroll.addView(form);

        new AlertDialog.Builder(this)
                .setTitle("یادداشت ژورنال")
                .setView(scroll)
                .setPositiveButton("ذخیره", (dialog, which) -> {

                    journalDb.saveNote(
                            transactionId,
                            plan.getText().toString().trim(),
                            target.getText().toString().trim(),
                            stop.getText().toString().trim(),
                            emotion.getText().toString().trim(),
                            mistake.getText().toString().trim(),
                            lesson.getText().toString().trim()
                    );

                    Toast.makeText(
                            this,
                            "یادداشت ژورنال ذخیره شد",
                            Toast.LENGTH_SHORT
                    ).show();

                    loadTrades();
                })
                .setNegativeButton("انصراف", null)
                .show();
    }

    private EditText field(String hint) {

        EditText edit = new EditText(this);

        edit.setHint(hint);
        edit.setTextSize(15);
        edit.setSingleLine(false);
        edit.setMinLines(1);
        edit.setMaxLines(3);

        return edit;
    }
}
