package com.example.nedenneden;

import android.animation.ArgbEvaluator;
import android.animation.ObjectAnimator;
import android.animation.ValueAnimator;
import android.graphics.Color;
import android.graphics.drawable.GradientDrawable;
import android.os.Bundle;
import android.os.CountDownTimer;
import android.os.Handler;
import android.os.Looper;
import android.util.DisplayMetrics;
import android.view.View;
import android.view.animation.LinearInterpolator;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.AppCompatButton;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Random;
import java.util.Set;

public class MainActivity extends AppCompatActivity {

    private static final int KAT_ILISKI = 0;
    private static final int KAT_AILE = 1;
    private static final int KAT_ARKADAS = 2;
    private static final int KAT_IS = 3;
    private static final int KAT_COCUK = 4;

    private FrameLayout mainRoot, emojiKatmani;
    private ScrollView mainScroll;
    private LinearLayout anaMenuEkrani, quizEkrani, sonucEkrani, hafizaEkrani;
    private LinearLayout soruKarti, sonucRozetKarti, hafizaGrid;

    private TextView txtMarkaRozet;
    private LinearLayout kartIliski, kartAile, kartArkadas, kartIs, kartCocuk, kartHafiza;

    private AppCompatButton btnMenuDonQuiz, btnSonucuGor;
    private TextView txtKategoriBaslik, txtSoruSayisi, txtSure, txtUyari, txtSoru;
    private AppCompatButton btnSecenek1, btnSecenek2, btnSecenek3, btnSecenek4;

    private TextView txtSonucKategori, txtSonucEtiket, txtSonucBaslik, txtSonucYuzde, txtSonucYorum;
    private AppCompatButton btnTekrar, btnMenuDonSonuc;

    private AppCompatButton btnMenuDonHafiza, btnHafizaYeni;
    private TextView txtHafizaHamle, txtHafizaEslesme, txtHafizaDurum;
    private final AppCompatButton[] hafizaButonlari = new AppCompatButton[16];
    private final List<String> hafizaKartlari = new ArrayList<>();
    private final boolean[] eslesenKartlar = new boolean[16];
    private final Handler hafizaHandler = new Handler(Looper.getMainLooper());
    private int ilkSecim = -1;
    private int ikinciSecim = -1;
    private boolean hafizaKilitli = false;
    private int hamleSayisi = 0;
    private int eslesmeSayisi = 0;

    private final Set<String> oncekiSorular = new HashSet<>();
    private final Random random = new Random();
    private final List<ObjectAnimator> emojiAnimatorleri = new ArrayList<>();
    private ValueAnimator arkaPlanAnimator;

    private int aktifKategori = KAT_ILISKI;
    private int sonSablon = -1;
    private int soruNumarasi = 0;
    private int cevaplananSoru = 0;
    private int toplamPuan = 0;
    private int sureDolanSoruSayisi = 0;
    private Soru mevcutSoruObj;
    private CountDownTimer geriSayim;

    private static class Secenek {
        String metin;
        int puan;

        Secenek(String metin, int puan) {
            this.metin = metin;
            this.puan = puan;
        }
    }

    private static class Soru {
        String metin;
        List<Secenek> secenekler;

        Soru(String metin, String s0, String s3, String s7, String s10) {
            this.metin = metin;
            this.secenekler = new ArrayList<>();
            this.secenekler.add(new Secenek(s0, 0));
            this.secenekler.add(new Secenek(s3, 3));
            this.secenekler.add(new Secenek(s7, 7));
            this.secenekler.add(new Secenek(s10, 10));
            Collections.shuffle(this.secenekler);
        }
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        mainRoot = findViewById(R.id.main);
        emojiKatmani = findViewById(R.id.emojiKatmani);
        mainScroll = findViewById(R.id.mainScroll);

        ViewCompat.setOnApplyWindowInsetsListener(mainScroll, (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        anaMenuEkrani = findViewById(R.id.anaMenuEkrani);
        quizEkrani = findViewById(R.id.quizEkrani);
        sonucEkrani = findViewById(R.id.sonucEkrani);
        hafizaEkrani = findViewById(R.id.hafizaEkrani);
        soruKarti = findViewById(R.id.soruKarti);
        sonucRozetKarti = findViewById(R.id.sonucRozetKarti);
        hafizaGrid = findViewById(R.id.hafizaGrid);

        txtMarkaRozet = findViewById(R.id.txtMarkaRozet);
        kartIliski = findViewById(R.id.kartIliski);
        kartAile = findViewById(R.id.kartAile);
        kartArkadas = findViewById(R.id.kartArkadas);
        kartIs = findViewById(R.id.kartIs);
        kartCocuk = findViewById(R.id.kartCocuk);
        kartHafiza = findViewById(R.id.kartHafiza);

        btnMenuDonQuiz = findViewById(R.id.btnMenuDonQuiz);
        btnSonucuGor = findViewById(R.id.btnSonucuGor);
        txtKategoriBaslik = findViewById(R.id.txtKategoriBaslik);
        txtSoruSayisi = findViewById(R.id.txtSoruSayisi);
        txtSure = findViewById(R.id.txtSure);
        txtUyari = findViewById(R.id.txtUyari);
        txtSoru = findViewById(R.id.txtSoru);

        btnSecenek1 = findViewById(R.id.btnSecenek1);
        btnSecenek2 = findViewById(R.id.btnSecenek2);
        btnSecenek3 = findViewById(R.id.btnSecenek3);
        btnSecenek4 = findViewById(R.id.btnSecenek4);

        txtSonucKategori = findViewById(R.id.txtSonucKategori);
        txtSonucEtiket = findViewById(R.id.txtSonucEtiket);
        txtSonucBaslik = findViewById(R.id.txtSonucBaslik);
        txtSonucYuzde = findViewById(R.id.txtSonucYuzde);
        txtSonucYorum = findViewById(R.id.txtSonucYorum);
        btnTekrar = findViewById(R.id.btnTekrar);
        btnMenuDonSonuc = findViewById(R.id.btnMenuDonSonuc);

        btnMenuDonHafiza = findViewById(R.id.btnMenuDonHafiza);
        btnHafizaYeni = findViewById(R.id.btnHafizaYeni);
        txtHafizaHamle = findViewById(R.id.txtHafizaHamle);
        txtHafizaEslesme = findViewById(R.id.txtHafizaEslesme);
        txtHafizaDurum = findViewById(R.id.txtHafizaDurum);

        hafizaTahtasiniOlustur();
        anaMenuTasariminiKur();

        kartIliski.setOnClickListener(v -> bolumuBaslat(KAT_ILISKI));
        kartAile.setOnClickListener(v -> bolumuBaslat(KAT_AILE));
        kartArkadas.setOnClickListener(v -> bolumuBaslat(KAT_ARKADAS));
        kartIs.setOnClickListener(v -> bolumuBaslat(KAT_IS));
        kartCocuk.setOnClickListener(v -> bolumuBaslat(KAT_COCUK));
        kartHafiza.setOnClickListener(v -> hafizaOyununuAc());

        btnSecenek1.setOnClickListener(v -> cevabiIsle(0));
        btnSecenek2.setOnClickListener(v -> cevabiIsle(1));
        btnSecenek3.setOnClickListener(v -> cevabiIsle(2));
        btnSecenek4.setOnClickListener(v -> cevabiIsle(3));

        btnSonucuGor.setOnClickListener(v -> {
            if (cevaplananSoru == 0) {
                new AlertDialog.Builder(MainActivity.this)
                        .setTitle("Dur Bakalım! 😂")
                        .setMessage("Daha tek bir soru bile çözmeden kaçmak yok! En az 1 soru cevapla, sonra sonucu gör.")
                        .setPositiveButton("Tamam", null)
                        .show();
            } else {
                sonucuGoster();
            }
        });

        btnMenuDonQuiz.setOnClickListener(v -> anaMenuyeDon());
        btnMenuDonSonuc.setOnClickListener(v -> anaMenuyeDon());
        btnMenuDonHafiza.setOnClickListener(v -> anaMenuyeDon());
        btnTekrar.setOnClickListener(v -> bolumuBaslat(aktifKategori));
        btnHafizaYeni.setOnClickListener(v -> hafizaOyununuBaslat());

        anaMenuyeDon();
    }

    private int dp(int deger) {
        return Math.round(deger * getResources().getDisplayMetrics().density);
    }

    private GradientDrawable yatayKart(String solRenk, String sagRenk, int radiusDp) {
        GradientDrawable d = new GradientDrawable(
                GradientDrawable.Orientation.LEFT_RIGHT,
                new int[]{Color.parseColor(solRenk), Color.parseColor(sagRenk)}
        );
        d.setCornerRadius(dp(radiusDp));
        return d;
    }

    private GradientDrawable cerceveliKutu(String dolguRenk, String kenarRenk, int radiusDp, int kenarDp) {
        GradientDrawable d = new GradientDrawable();
        d.setColor(Color.parseColor(dolguRenk));
        d.setCornerRadius(dp(radiusDp));
        d.setStroke(dp(kenarDp), Color.parseColor(kenarRenk));
        return d;
    }

    private void animasyonlaGoster(View view) {
        view.setAlpha(0f);
        view.setTranslationY(dp(16));
        view.animate().alpha(1f).translationY(0f).setDuration(250).start();
    }

    private void hareketliArkaPlanBaslat(String c1, String c2, String c3, String c4, String[] emojiler) {
        if (arkaPlanAnimator != null) {
            arkaPlanAnimator.cancel();
        }
        int renk1 = Color.parseColor(c1);
        int renk2 = Color.parseColor(c2);
        int renk3 = Color.parseColor(c3);
        int renk4 = Color.parseColor(c4);

        GradientDrawable gd = new GradientDrawable(
                GradientDrawable.Orientation.TL_BR,
                new int[]{renk1, renk2}
        );
        mainRoot.setBackground(gd);

        ArgbEvaluator evaluator = new ArgbEvaluator();
        arkaPlanAnimator = ValueAnimator.ofFloat(0f, 1f);
        arkaPlanAnimator.setDuration(3800);
        arkaPlanAnimator.setRepeatCount(ValueAnimator.INFINITE);
        arkaPlanAnimator.setRepeatMode(ValueAnimator.REVERSE);
        arkaPlanAnimator.addUpdateListener(anim -> {
            float f = (float) anim.getAnimatedValue();
            int ust = (int) evaluator.evaluate(f, renk1, renk3);
            int alt = (int) evaluator.evaluate(f, renk2, renk4);
            gd.setColors(new int[]{ust, alt});
        });
        arkaPlanAnimator.start();

        emojiKatmaniniGuncelle(emojiler);
    }

    private void emojiKatmaniniGuncelle(String[] emojiler) {
        for (ObjectAnimator a : emojiAnimatorleri) {
            a.cancel();
        }
        emojiAnimatorleri.clear();
        emojiKatmani.removeAllViews();

        DisplayMetrics dm = getResources().getDisplayMetrics();
        int genislik = Math.max(dm.widthPixels, dp(320));
        int yukseklik = Math.max(dm.heightPixels, dp(600));

        for (int i = 0; i < 14; i++) {
            TextView tv = new TextView(this);
            tv.setText(emojiler[i % emojiler.length]);
            tv.setTextSize(26 + random.nextInt(18));
            tv.setAlpha(0.28f);

            float x = random.nextInt(Math.max(1, genislik - dp(56)));
            float y = random.nextInt(Math.max(1, yukseklik - dp(56)));
            tv.setX(x);
            tv.setY(y);
            emojiKatmani.addView(tv);

            float mesafe = dp(22 + random.nextInt(34));
            ObjectAnimator yAnim = ObjectAnimator.ofFloat(tv, "translationY", y - mesafe, y + mesafe);
            yAnim.setDuration(2200 + random.nextInt(2200));
            yAnim.setRepeatCount(ValueAnimator.INFINITE);
            yAnim.setRepeatMode(ValueAnimator.REVERSE);
            yAnim.setInterpolator(new LinearInterpolator());
            yAnim.start();
            emojiAnimatorleri.add(yAnim);

            ObjectAnimator rAnim = ObjectAnimator.ofFloat(tv, "rotation", -22f, 22f);
            rAnim.setDuration(1800 + random.nextInt(2000));
            rAnim.setRepeatCount(ValueAnimator.INFINITE);
            rAnim.setRepeatMode(ValueAnimator.REVERSE);
            rAnim.start();
            emojiAnimatorleri.add(rAnim);
        }
    }

    private void anaMenuTasariminiKur() {
        txtMarkaRozet.setBackground(cerceveliKutu("#55FF4D6D", "#FFF176", 50, 2));
        kartIliski.setBackground(yatayKart("#E11D48", "#FB7185", 20));
        kartAile.setBackground(yatayKart("#EA580C", "#FACC15", 20));
        kartArkadas.setBackground(yatayKart("#7C3AED", "#E879F9", 20));
        kartIs.setBackground(yatayKart("#0D9488", "#2DD4BF", 20));
        kartCocuk.setBackground(yatayKart("#0284C7", "#38BDF8", 20));
        kartHafiza.setBackground(yatayKart("#16A34A", "#84CC16", 20));
    }

    private void anaMenuyeDon() {
        if (geriSayim != null) {
            geriSayim.cancel();
        }
        hafizaHandler.removeCallbacksAndMessages(null);

        hareketliArkaPlanBaslat(
                "#311068", "#134E5E", "#7B1FA2", "#D81B60",
                new String[]{"😂", "🚩", "🤡", "🔥", "🧠", "🦄", "🍕", "💅"}
        );

        quizEkrani.setVisibility(View.GONE);
        sonucEkrani.setVisibility(View.GONE);
        hafizaEkrani.setVisibility(View.GONE);
        anaMenuEkrani.setVisibility(View.VISIBLE);
        animasyonlaGoster(anaMenuEkrani);
    }

    private void bolumTemasiniUygula(int kategori) {
        String kartDolgu, kartKenar, btnDolgu, btnKenar;
        String vurgu1, vurgu2, metinRenk, altMetin, rozetDolgu, baslik;

        if (kategori == KAT_ILISKI) {
            baslik = "NEDEN NEDEN • İLİŞKİ";
            hareketliArkaPlanBaslat(
                    "#880E4F", "#311B92", "#D81B60", "#4A148C",
                    new String[]{"🚩", "💔", "🤡", "👀", "💅", "🔥"}
            );
            kartDolgu = "#CC4A0D2E"; kartKenar = "#FF80AB";
            btnDolgu = "#CC320A20"; btnKenar = "#FF4D6D";
            vurgu1 = "#E11D48"; vurgu2 = "#FF4D6D";
            metinRenk = "#FFFFFF"; altMetin = "#FFE4E6"; rozetDolgu = "#CC5C123A";
        } else if (kategori == KAT_AILE) {
            baslik = "NEDEN NEDEN • AİLE";
            hareketliArkaPlanBaslat(
                    "#BF360C", "#E65100", "#FF6F00", "#8D6E63",
                    new String[]{"🏠", "🩴", "☕", "🍲", "😂", "📢"}
            );
            kartDolgu = "#CC54210A"; kartKenar = "#FDE047";
            btnDolgu = "#CC3D1707"; btnKenar = "#FDBA74";
            vurgu1 = "#EA580C"; vurgu2 = "#FACC15";
            metinRenk = "#FFFFFF"; altMetin = "#FEF3C7"; rozetDolgu = "#CC6B2A0C";
        } else if (kategori == KAT_ARKADAS) {
            baslik = "NEDEN NEDEN • ARKADAŞ";
            hareketliArkaPlanBaslat(
                    "#4A148C", "#1A237E", "#8E24AA", "#EC407A",
                    new String[]{"🎉", "🐍", "💸", "🍕", "🤣", "👻"}
            );
            kartDolgu = "#CC320E66"; kartKenar = "#F0ABFC";
            btnDolgu = "#CC220B4A"; btnKenar = "#C084FC";
            vurgu1 = "#7C3AED"; vurgu2 = "#EC4899";
            metinRenk = "#FFFFFF"; altMetin = "#F3E8FF"; rozetDolgu = "#CC421482";
        } else if (kategori == KAT_IS) {
            baslik = "NEDEN NEDEN • İŞ HAYATI";
            hareketliArkaPlanBaslat(
                    "#00695C", "#0D47A1", "#00838F", "#283593",
                    new String[]{"💼", "☕", "🫠", "💻", "📈", "🤡"}
            );
            kartDolgu = "#CC0F4C5C"; kartKenar = "#5EEAD4";
            btnDolgu = "#CC0A3440"; btnKenar = "#2DD4BF";
            vurgu1 = "#0D9488"; vurgu2 = "#38BDF8";
            metinRenk = "#FFFFFF"; altMetin = "#CCFBF1"; rozetDolgu = "#CC145E70";
        } else {
            baslik = "NEDEN NEDEN • ÇOCUK OYUNU";
            hareketliArkaPlanBaslat(
                    "#38BDF8", "#FDE047", "#F472B6", "#4ADE80",
                    new String[]{"🎈", "🦄", "🚀", "🌈", "🦖", "⭐"}
            );
            kartDolgu = "#F2FFFFFF"; kartKenar = "#0284C7";
            btnDolgu = "#F2FFFFFF"; btnKenar = "#38BDF8";
            vurgu1 = "#0284C7"; vurgu2 = "#EC4899";
            metinRenk = "#0F172A"; altMetin = "#0F172A"; rozetDolgu = "#F2FFFFFF";
        }

        txtKategoriBaslik.setText(baslik);
        txtKategoriBaslik.setTextColor(Color.parseColor(altMetin));
        txtSonucKategori.setText(baslik);
        txtSonucKategori.setTextColor(Color.parseColor(altMetin));

        btnMenuDonQuiz.setBackground(cerceveliKutu(rozetDolgu, kartKenar, 50, 1));
        btnMenuDonQuiz.setTextColor(Color.parseColor(metinRenk));

        btnMenuDonSonuc.setBackground(cerceveliKutu(rozetDolgu, kartKenar, 16, 1));
        btnMenuDonSonuc.setTextColor(Color.parseColor(metinRenk));

        txtSoruSayisi.setBackground(cerceveliKutu(rozetDolgu, kartKenar, 50, 1));
        txtSoruSayisi.setTextColor(Color.parseColor(metinRenk));

        txtSure.setBackground(cerceveliKutu(rozetDolgu, kartKenar, 50, 1));

        soruKarti.setBackground(cerceveliKutu(kartDolgu, kartKenar, 22, 2));
        txtSoru.setTextColor(Color.parseColor(metinRenk));

        sonucRozetKarti.setBackground(cerceveliKutu(kartDolgu, vurgu2, 24, 2));
        txtSonucEtiket.setTextColor(Color.parseColor(altMetin));

        txtSonucYorum.setBackground(cerceveliKutu(kartDolgu, kartKenar, 20, 2));
        txtSonucYorum.setTextColor(Color.parseColor(metinRenk));

        AppCompatButton[] butonlar = {btnSecenek1, btnSecenek2, btnSecenek3, btnSecenek4};
        for (AppCompatButton btn : butonlar) {
            btn.setBackground(cerceveliKutu(btnDolgu, btnKenar, 16, 2));
            btn.setTextColor(Color.parseColor(metinRenk));
        }

        btnSonucuGor.setBackground(yatayKart(vurgu1, vurgu2, 16));
        btnSonucuGor.setTextColor(Color.WHITE);

        btnTekrar.setBackground(yatayKart(vurgu1, vurgu2, 16));
        btnTekrar.setTextColor(Color.WHITE);

        if (kategori == KAT_COCUK) {
            txtUyari.setBackground(cerceveliKutu("#FEF3C7", "#F59E0B", 14, 2));
            txtUyari.setTextColor(Color.parseColor("#B45309"));
            txtUyari.setText("Hadi minik kaşif, bir şık seçip maceraya devam edelim! 🚀");
        } else {
            txtUyari.setBackground(cerceveliKutu("#CC7F1D1D", "#FCA5A5", 14, 2));
            txtUyari.setTextColor(Color.parseColor("#FFFFFF"));
            txtUyari.setText("İlişkin için bu kadar çok düşünüyorsan toksik olan sensin! 😂");
        }
    }

    private void bolumuBaslat(int kategori) {
        aktifKategori = kategori;
        sonSablon = -1;
        soruNumarasi = 0;
        cevaplananSoru = 0;
        toplamPuan = 0;
        sureDolanSoruSayisi = 0;

        bolumTemasiniUygula(kategori);

        anaMenuEkrani.setVisibility(View.GONE);
        sonucEkrani.setVisibility(View.GONE);
        hafizaEkrani.setVisibility(View.GONE);
        quizEkrani.setVisibility(View.VISIBLE);
        siradakiSinirsizSoruyuYukle();
    }

    private String sec(String... liste) {
        return liste[random.nextInt(liste.length)];
    }

    private void siradakiSinirsizSoruyuYukle() {
        if (geriSayim != null) {
            geriSayim.cancel();
        }
        if (oncekiSorular.size() > 400) {
            oncekiSorular.clear();
        }

        txtUyari.setVisibility(View.GONE);
        soruNumarasi++;

        int sablon = random.nextInt(6);
        if (sablon == sonSablon) {
            sablon = (sablon + 1 + random.nextInt(5)) % 6;
        }
        sonSablon = sablon;

        Soru yeniSoru = kategoriyeGoreSoruUret(aktifKategori, sablon);
        int deneme = 0;
        while (oncekiSorular.contains(yeniSoru.metin) && deneme < 20) {
            sablon = random.nextInt(6);
            yeniSoru = kategoriyeGoreSoruUret(aktifKategori, sablon);
            deneme++;
        }
        oncekiSorular.add(yeniSoru.metin);
        mevcutSoruObj = yeniSoru;

        txtSoruSayisi.setText("Soru #" + soruNumarasi + " • Sınırsız");
        txtSoru.setText(soruNumarasi + ". " + mevcutSoruObj.metin);
        btnSecenek1.setText("A)  " + mevcutSoruObj.secenekler.get(0).metin);
        btnSecenek2.setText("B)  " + mevcutSoruObj.secenekler.get(1).metin);
        btnSecenek3.setText("C)  " + mevcutSoruObj.secenekler.get(2).metin);
        btnSecenek4.setText("D)  " + mevcutSoruObj.secenekler.get(3).metin);

        animasyonlaGoster(soruKarti);
        sayaciBaslat();
    }

    private Soru kategoriyeGoreSoruUret(int kategori, int sablon) {
        switch (kategori) {
            case KAT_ILISKI:
                return iliskiSorusuUret(sablon);
            case KAT_AILE:
                return aileSorusuUret(sablon);
            case KAT_ARKADAS:
                return arkadasSorusuUret(sablon);
            case KAT_IS:
                return isSorusuUret(sablon);
            default:
                return cocukSorusuUret(sablon);
        }
    }

    private Soru iliskiSorusuUret(int sablon) {
        switch (sablon) {
            case 0:
                return new Soru(
                        "Birlikte " + sec("kafede otururken", "akşam yemeğindeyken", "sahilde yürürken", "AVM'de gezerken", "konser çıkışında", "vapurda giderken", "sinema sırasında")
                                + " karşınıza " + sec("eski flörtü", "eski bir arkadaşı", "karşı cinsten bir tanıdığı", "iş yerinden biri", "spor salonundan biri") + " çıktı. Nasıl davrandı?",
                        sec("Beni gururla tanıştırdı, ortam hiç gerilmedi", "Gayet doğal davrandı, sohbete dahil etti"),
                        sec("Kısaca selamlaşıp geçti ama hafif gerildi", "Bir an duraksadı ama sonra normalleşti"),
                        sec("Beni hiç tanıştırmadı, yokmuşum gibi davrandı", "Yolunu değiştirip konuyu kapattı"),
                        sec("Sonrasında 'Niye ona baktın?' diye hesap sordu", "Kıskançlık krizi çıkarıp günümü zehir etti")
                );
            case 1:
                return new Soru(
                        sec("Gece yarısı", "En yoğun iş saatinde", "Arkadaşlarınla dışarıdayken", "Spor yaparken", "Ailenle yemekteyken", "Hafta sonu sabahı")
                                + " " + sec("mesajına 2 saat geç döndün", "aramasını açamadın", "story atıp mesajını unuttun", "şarjın bittiği için ulaşamadı", "görüldü atıp işine daldın") + ". Tepkisi ne oldu?",
                        sec("Müsait olunca dönersin diye anlayışla karşıladı", "Hiç sorun etmedi, keyfin yerinde mi diye sordu"),
                        sec("Merak ettim diye tatlı bir sitem etti", "Biraz bozuldu ama açıklayınca hemen yumuşadı"),
                        sec("İki gün trip atıp soğuk davrandı", "Bilerek mesajlarıma geç dönüp intikam aldı"),
                        sec("20 cevapsız arama bırakıp anlık konum istedi", "Beni suçlayıp ağır laflar söyledi")
                );
            case 2:
                return new Soru(
                        sec("Instagram'da", "TikTok'ta", "WhatsApp'ta", "X'te", "Snapchat'te")
                                + " " + sec("eski sevgilisinin fotoğrafını beğendiğini gördün", "gizli yan hesabı olduğunu öğrendin", "çevrimiçi olup mesajına dönmediğini gördün", "hikayelerini senden gizlediğini fark ettin", "gece yarısı tanımadığın birini eklediğini gördün") + ". Ne dedi?",
                        sec("Açıkça ve dürüstçe açıkladı, içimi rahatlattı", "Haklısın deyip güven verici davrandı"),
                        sec("Biraz savunmaya geçti ama sonra mantıklı konuştu", "Önemli değil deyip konuyu yumuşattı"),
                        sec("'Sen beni mi takip ediyorsun?' deyip beni suçladı", "Kaçamak cevaplar verip telefonu sakladı"),
                        sec("Paranoyak olduğumu söyleyip kavgaya çevirdi", "Anında engel atmakla tehdit etti")
                );
            case 3:
                return new Soru(
                        sec("Sohbette", "İlk buluşmada", "Tatil planı yaparken", "Kahve içerken")
                                + " " + sec("kıyafet tercihlerin", "yakın arkadaş çevren", "telefon şifren", "geç saatte dışarı çıkman", "tek başına tatile çıkman") + " konusu açıldı. Tavrı nasıldı?",
                        sec("Sınırlarıma ve kararlarıma tamamen saygılıydı", "Kendi hayatın, sana güveniyorum dedi"),
                        sec("Hassasiyetlerini kibar bir dille paylaştı", "Ufak çekincesini söyledi ama baskı kurmadı"),
                        sec("Şaka yollu yasaklar ve kurallar koymaya çalıştı", "İmalı laflarla yönlendirmeye çalıştı"),
                        sec("'Benim dediğim gibi olacak' diye ültimatom verdi", "Şimdiden her şeyime karışmaya başladı")
                );
            case 4:
                return new Soru(
                        sec("İlk kahve buluşmasında", "Şık bir akşam yemeğinde", "Hafta sonu kahvaltısında", "Sinema sonrasında", "Tatlı yemeye gittiğinizde")
                                + " " + sec("hesap masaya geldiğinde", "sipariş yanlış geldiğinde", "trafikte 1 saat takıldığınızda", "yağmura yakalandığınızda") + " nasıl davrandı?",
                        sec("Gayet kibar ve çözüm odaklı davrandı", "Gülüp geçti, anı eğlenceli hale getirdi"),
                        sec("Kısa bir gerginlik oldu ama hızlıca toparladı", "Biraz söylendi ama sonra normale döndü"),
                        sec("Bütün günün enerjisini düşürüp surat astı", "Bunu sürekli başıma kakıp imalı konuştu"),
                        sec("Aniden kaçamak yapıp tüm sinirini benden çıkardı", "Buluşmayı yarıda kesip ortamı gerdi")
                );
            default:
                return new Soru(
                        sec("İlk 15 dakikada", "Güzel bir sohbetin ortasında", "Tartışma sırasında", "Gelecek planları konuşurken", "Yemek yerken")
                                + " " + sec("eski sevgilisinden bahsetti", "hatalı olduğu halde özür dilemesi gerekti", "seni eski flörtüyle kıyasladı", "eski travmalarını dökmeye başladı") + ". Devamı nasıldı?",
                        sec("Olgunca davrandı, konuyu sağlıklı kapattı", "İçtenlikle özür dileyip güven verdi"),
                        sec("Biraz uzattı ama rahatsız olunca durdu", "Üstü kapalı gönlümü almaya çalıştı"),
                        sec("Beni alınganlıkla suçlayıp konuyu çevirdi", "Sürekli geçmişi kurcalayıp modumu düşürdü"),
                        sec("Asla hata kabul etmedi, üste çıkıp bir de küstü", "Eski fotoğrafları gösterip hâlâ unutmadığını belli etti")
                );
        }
    }

    private Soru aileSorusuUret(int sablon) {
        switch (sablon) {
            case 0:
                return new Soru(
                        sec("Bayram ziyaretinde", "Akşam yemeğinde", "Misafirlerin yanında", "Hafta sonu kahvaltısında", "Aile WhatsApp grubunda")
                                + " " + sec("okul/iş başarın", "evlilik veya ilişki durumun", "dış görünüşün", "gelecek planların", "harcamaların") + " konuşuldu. Tepkileri nasıl?",
                        sec("Beni destekleyip kararlarıma saygı duyduklarını gösterdiler", "Gurur duyduklarını söyleyip moral verdiler"),
                        sec("Klasik nasihat verdiler ama iyi niyetliydiler", "Ufak takıldılar ama hemen konuyu değiştirdiler"),
                        sec("Başka akrabaların çocuklarıyla kıyaslayıp durdular", "İmalı sözlerle baskı kurmaya çalıştılar"),
                        sec("Herkesin içinde beni eleştirip küçük düşürdüler", "Söz hakkı vermeden hayatıma karıştılar")
                );
            case 1:
                return new Soru(
                        "Evde " + sec("odanda dinlenirken", "telefonda konuşurken", "kendi işinle ilgilenirken", "ders veya iş çalışırken", "arkadaşınla plan yaparken")
                                + " özel alanına saygı nasıl?",
                        sec("Kapımı çalıp girerler, özel alanıma çok saygılılar", "Beni rahatsız etmeden sakin bir alan tanırlar"),
                        sec("Bazen unutup direkt girerler ama uyarınca dikkat ederler", "Merak ederler ama sınırı aşmazlar"),
                        sec("Sürekli kimle konuştuğumu ve ne yaptığımı sorgularlar", "Kapı kapalıysa hemen şüphelenip söylenirler"),
                        sec("Hiç özel alanım yok, eşyalarımı bile kurcalarlar", "'Bu evde gizli saklı olmaz' deyip her şeye karışırlar")
                );
            case 2:
                return new Soru(
                        "Kendi kararınla " + sec("yeni bir iş/bölüm seçtiğinde", "farklı bir şehre gitmek istediğinde", "yeni bir girişim düşündüğünde", "yeni bir hobiye başladığında", "arkadaşlarınla tatile çıkmak istediğinde")
                                + " aile tepkisi ne olur?",
                        sec("Fikirlerini söyler ama son kararı bana bırakırlar", "Yanındayız deyip cesaret verirler"),
                        sec("Başta endişelenirler ama anlatınca ikna olurlar", "Temkinli yaklaşırlar ama engel olmazlar"),
                        sec("Sürekli olumsuz senaryolar çizip hevesimi kırarlar", "'Başaramazsın, boş iş' deyip geçiştirirler"),
                        sec("Duygusal baskı yapıp beni suçlu hissettirirler", "Sebepsiz yere yasaklayıp tartışma çıkarırlar")
                );
            case 3:
                return new Soru(
                        "Aile içinde " + sec("ufak bir tartışma çıktığında", "fikir ayrılığı yaşadığınızda", "yanlış anlaşılma olduğunda", "ev işleri paylaşılırken", "stresli bir akşamda")
                                + " iletişim nasıl ilerliyor?",
                        sec("Sakinleşip birbirimizi dinleyerek ortak yol buluruz", "Hatalı olan özür diler, konu tatlıya bağlanır"),
                        sec("Biraz sesler yükselse de kısa sürede barışırız", "Kısa bir sessizlik olur ama sonra normale döneriz"),
                        sec("Günlerce küs kalıp dolaylı laf sokmalar başlar", "Eski defterlerin hepsi tek tek açılır"),
                        sec("Kimse hatasını kabul etmez, sürekli bana yüklenilir", "Büyük bir drama çıkar ve huzur haftalarca bozulur")
                );
            case 4:
                return new Soru(
                        sec("Bir başarı kazandığında", "Moralin bozuk olduğunda", "Çok yorgun eve geldiğinde", "Sınav veya iş stresi yaşadığında", "Kendi paranı harcarken")
                                + " evdeki yaklaşım nasıl?",
                        sec("Beni dinleyip destek olurlar, gerçekten yanımdalar", "Başarımı kutlar, kararlarıma güvenirler"),
                        sec("Çok belli etmeseler de arkamda dururlar", "Kısa da olsa ilgilenip halimi hatırımı sorarlar"),
                        sec("'Daha iyisini yapabilirdin' ya da 'Abartma' derler", "Nereye ne harcadığımı kuruşuna kadar sorgularlar"),
                        sec("Tamamen ilgisiz kalırlar ya da üstüme daha çok yüklenirler", "Zor anımda bile 'Senin yüzünden' diyerek suçlarlar")
                );
            default:
                return new Soru(
                        sec("Pazar sabahı uyurken", "İzin gününde dinlenirken", "Geç saatte dışarı çıkmak istediğinde", "Sevgilinden bahsettiğinde")
                                + " evde neler yaşanır?",
                        sec("Herkes birbirinin dinlenmesine ve planına saygı duyar", "Haber ver yeter deyip güvenirler"),
                        sec("Biraz detay sorarlar ama sorun çıkarmazlar", "Ufak sitem olur ama tatlıya bağlanır"),
                        sec("Saat başı arayıp baskı kurarlar", "Dinlendiğimi görünce sürekli söylenip iş çıkarırlar"),
                        sec("Beni çocuk gibi kısıtlayıp kavga çıkarırlar", "En ufak isteğimde evi drama alanına çevirirler")
                );
        }
    }

    private Soru arkadasSorusuUret(int sablon) {
        switch (sablon) {
            case 0:
                return new Soru(
                        "En yakın arkadaşına " + sec("çok gizli bir sırrını anlattığında", "zor bir durumunu paylaştığında", "kimsenin bilmediği bir planını söylediğinde", "kalp kırıklığını açtığında")
                                + " nasıl davranır?",
                        sec("Mezara kadar saklar, kimseye tek kelime etmez", "Yargılamadan dinler ve güvenimi asla boşa çıkarmaz"),
                        sec("Saklar ama bazen heyecandan ağzından kaçırmaya yaklaşır", "Dinler ama çok da üzerine düşmez"),
                        sec("Ertesi gün ortak grupta imalı şakalar yapar", "'Sadece bir kişiye söyledim' diyerek başka yere taşır"),
                        sec("Tartıştığımız ilk anda sırrımı bana karşı koz yapar", "Bütün çevreye abartarak anlatır")
                );
            case 1:
                return new Soru(
                        "Arkadaşının " + sec("hayatına yeni sevgili girdiğinde", "yeni bir ortama girdiğinde", "işi biraz yoğunlaştığında", "tatile çıktığında", "popülerliği arttığında")
                                + " sana tavrı nasıl değişir?",
                        sec("İletişimimiz hiç kopmaz, bana her zaman vakit ayırır", "Yeni hayatını da paylaşır, beni asla unutmaz"),
                        sec("Biraz seyrek görüşürüz ama mesajlaşıp haberleşiriz", "Yoğunluğunu söyleyip gönlümü alır"),
                        sec("Aylarca arayıp sormaz, sadece işi düşünce yazar", "Planlarımızı son dakika sürekli iptal eder"),
                        sec("Beni tamamen siler, ayrılınca hiçbir şey olmamış gibi döner", "Yeni çevresinde beni tanımamazlıktan gelir")
                );
            case 2:
                return new Soru(
                        "Sen " + sec("yeni bir iş veya terfi aldığında", "istediğin bir şeyi başardığında", "güzel bir haber paylaştığında", "yeni bir şey aldığında", "mutlu bir ilişkiye başladığında")
                                + " ilk tepkisi ne olur?",
                        sec("Benden çok sevinir, gerçekten kutlar", "İçtenlikle gurur duyduğunu belli eder"),
                        sec("Tebrik eder ama biraz mesafeli kalır", "Sevinir ama hemen kendi konusuna geçer"),
                        sec("'Şansın yaver gitmiş' deyip emeğimi küçümser", "Sevinmiş gibi yapıp arkasından laf sokar"),
                        sec("Açıkça kıskanıp soğuk davranmaya başlar", "Mutluluğumu bozacak negatif yorumlar yapar")
                );
            case 3:
                return new Soru(
                        "Arkadaşınla " + sec("kafede oturduğunuzda", "yemek yediğinizde", "ortak tatile çıktığınızda", "konser bileti alırken", "hediye organize ederken")
                                + " para ve hesap mevzusu nasıl işler?",
                        sec("Herkes adil şekilde üstüne düşeni öder, lafı olmaz", "Bir gün o bir gün ben öderiz, hesap kitap yapmayız"),
                        sec("Herkes kendi yediğini hesaplar ama sorun çıkmaz", "Bazen unutur ama hatırlatınca hemen gönderir"),
                        sec("Sürekli 'IBAN at yarın atayım' deyip aylarca sallıyor", "Hesap gelince hep tuvalete ya da telefona kaçıyor"),
                        sec("Hep benden geçinir, isteyince de trip atar", "Ortak harcamada uyanıklık yapıp bana kitler")
                );
            case 4:
                return new Soru(
                        "Arkadaşın " + sec("kalabalık bir masada", "yeni tanıştığınız insanların yanında", "sosyal medya yorumlarında", "ortak WhatsApp grubunda", "parti ortamında")
                                + " sana nasıl davranır?",
                        sec("Beni her zaman destekler, arkamda durur", "Hem espri yapar hem de saygıyı asla bozmaz"),
                        sec("Arada ufak takılır ama sınırını bilir", "Bazen gaza gelip abartır ama sonra özür diler"),
                        sec("Başkalarını güldürmek için sürekli benimle dalga geçer", "Utanacağım anıları herkesin içinde anlatır"),
                        sec("Beni aşağılayarak kendini öne çıkarmaya çalışır", "Arkamdan konuşup yüzüme gülümser")
                );
            default:
                return new Soru(
                        sec("Hafta sonu buluşmanız", "Doğum günü planın", "Kahve sözünüz", "Sinema planınız", "Tatildeki buluşmanız")
                                + " varken dakiklik ve söz tutma durumu nasıl?",
                        sec("Sözüne sadıktır, aksilik olursa önceden haber verir", "Zamanında gelir ve planımıza özen gösterir"),
                        sec("15-20 dakika geç kalır ama gönlümü alır", "Bazen erteler ama mutlaka telafi eder"),
                        sec("Tam çıkacakken son dakika bahane uydurup eker", "Beni bekletip özür bile dilemez"),
                        sec("Beni ekip aynı saatte başkasıyla story atar", "Sadece canı sıkılınca arar, beni yedek görür")
                );
        }
    }

    private Soru isSorusuUret(int sablon) {
        switch (sablon) {
            case 0:
                return new Soru(
                        "Yöneticiye " + sec("ortak hazırladığınız raporu", "senin bulduğun fikri", "haftalarca uğraştığın sunumu", "çözdüğün büyük krizi", "yaptığın satış başarısını")
                                + " aktarırken iş arkadaşın ne yaptı?",
                        sec("Emeğimi açıkça söyledi, hakkımı tam verdi", "Ortak başardığımızı vurgulayıp beni de öne çıkardı"),
                        sec("Genel olarak ekipçe yaptık dedi, detay vermedi", "Adımı kısaca geçip kendi kısmını anlattı"),
                        sec("Benim fikrimi sanki kendi fikriymiş gibi sundu", "Toplantıda benim ismimi hiç anmadı"),
                        sec("Tüm başarıyı sahiplenip eksikleri benim üstüme attı", "Beni devre dışı bırakıp yöneticiye tek başına gitti")
                );
            case 1:
                return new Soru(
                        sec("Cuma akşamı çıkış saatinde", "İzinli olduğun günde", "Öğle molasındayken", "Kendi işlerin başından aşkınken", "Vardiya devrinde")
                                + " kendi görevini sana paslamaya çalıştı. Tavrı nasıldı?",
                        sec("Gerçekten acilse kibarca rica eder, sonra mutlaka destek olur", "Müsait değilsem hiç ısrar etmez, saygı duyar"),
                        sec("Biraz sıkıştırır ama hayır deyince uzatmaz", "Rica eder ama kendi de işin bir ucundan tutar"),
                        sec("Emrivaki yapıp 'Sen halledersin' deyip kaçar", "Kendi işini sürekli bana kitlemeye çalışır"),
                        sec("Yapmayınca yöneticiye 'Yardımcı olmadı' diye şikayet eder", "Mağdur rolü oynayıp tüm yükü sırtıma yıkar")
                );
            case 2:
                return new Soru(
                        sec("Kahve molasında", "Yemekhanede", "Ofis sohbet grubunda", "Mesai arasında", "Çıkış servisinde")
                                + " iş arkadaşının dedikodu ve ekip kültürü nasıl?",
                        sec("Kimsenin arkasından konuşmaz, pozitif ortam kurar", "Sadece iş ve keyifli konulardan sohbet eder"),
                        sec("Arada ofis gündemini konuşur ama zarar vermez", "Dinler ama kimseyi hedef almaz"),
                        sec("Herkesin arkasından konuşup yüzüne çok samimi davranır", "Özel hayatları sürekli mercek altına alır"),
                        sec("İnsanları birbirine düşürüp yöneticilere laf taşır", "Söylediğim her cümleyi çarpıtıp başkasına aktarır")
                );
            case 3:
                return new Soru(
                        "İş yerinde " + sec("ekipçe ufak bir hata yapıldığında", "müşteri şikayeti geldiğinde", "teslim tarihi geciktiğinde", "sistemde sorun çıktığında", "hedef tutmadığında")
                                + " nasıl bir tutum sergiler?",
                        sec("Suçlu aramak yerine hemen çözüme odaklanır", "Kendi payı varsa dürüstçe üstlenir"),
                        sec("Biraz panikler ama sonra birlikte çözeriz", "Hemen savunmaya geçer ama kimseyi yakmaz"),
                        sec("Kendi hatasını gizleyip topu başkasına atar", "Mailde herkesi CC'leyip beni zor durumda bırakır"),
                        sec("Kendini kurtarmak için suçu doğrudan benim üstüme yıkar", "Yöneticiye gidip tüm sorumluluğu bana yükler")
                );
            case 4:
                return new Soru(
                        sec("Ekip toplantısında konuşurken", "Yeni bir öneri sunduğunda", "Bir sorunu açıklarken", "Müşteriyle görüşürken", "Eğitim sırasında")
                                + " iş arkadaşının sana yaklaşımı nasıl?",
                        sec("Sözümü bitirmemi bekler, fikrimi destekler", "Yapıcı ve saygılı katkılar sunar"),
                        sec("Bazen heyecanla araya girer ama özür diler", "Farklı düşünür ama kibar şekilde söyler"),
                        sec("Sürekli sözümü kesip göz devirir", "Fikrimi küçümseyip ciddiye almaz"),
                        sec("Herkesin içinde alaycı tavırla beni bozmaya çalışır", "Önerimi reddedip 5 dakika sonra kendi fikri gibi satar")
                );
            default:
                return new Soru(
                        sec("Yeni başlayan birine destek olurken", "Yoğun kampanya haftasında", "Yıllık izin planlanırken", "Ortak bir hedefe koşarken")
                                + " ekip arkadaşlığı nasıldır?",
                        sec("Bilgisini paylaşır, herkesin işini kolaylaştırır", "Adil ve destekleyici bir takım oyuncusudur"),
                        sec("Kendi işini düzgün yapar ama fazla inisiyatif almaz", "Sorulursa yardımcı olur"),
                        sec("Kritik bilgileri paylaşmayıp tek güç olmaya çalışır", "Hep en rahat günleri ve kolay işleri kendine seçer"),
                        sec("Başkasının zor durumda kalmasından gizlice keyif alır", "Sürekli şikayet edip tüm ekibin enerjisini dibe çeker")
                );
        }
    }

    private Soru cocukSorusuUret(int sablon) {
        switch (sablon) {
            case 0:
                return new Soru(
                        "Bir sabah uyandın ve " + sec("uçabilme gücü", "hayvanlarla konuşabilme gücü", "görünmez olma gücü", "zamanı durdurma gücü", "dev zıplama gücü")
                                + " kazandın! İlk ne yapardın?",
                        sec("Dünyayı gezip yardıma ihtiyacı olanlara koşardım", "Tüm sokak hayvanlarına kocaman oyun parkı yapardım"),
                        sec("Bulutların üstünde zıplayıp gökkuşağına dokunurdum", "En yakın arkadaşımla gizli bir macera başlatırdım"),
                        sec("Dev bir dondurma kalesi kurup parti verirdim", "Uzaya çıkıp yıldızlarla saklambaç oynardım"),
                        sec("Süper kahraman kostümü tasarlayıp şehri korurdum", "Dinozorların zamanına gidip onlarla arkadaş olurdum")
                );
            case 1:
                return new Soru(
                        sec("Sihirli bir ormanda", "Renkli bir uzay gemisinde", "Denizin altındaki şehirde", "Bulutların üstündeki adada", "Şeker dağı tepesinde")
                                + " konuşan sevimli bir dostla karşılaştın! Bu kim olurdu?",
                        sec("Şakacı ve dans eden minik bir penguen", "Gözlüklü ve her şeyi bilen bilge bir baykuş"),
                        sec("Gökkuşağı kanatlı yavru bir ejderha", "Kocaman kulaklı zıplayan sihirli bir tavşan"),
                        sec("Şarkı söyleyen neşeli bir yunus", "Yıldız tozu saçan minik bir robot"),
                        sec("Harita okuyan cesur bir kedi kaptan", "Balonlarla uçan komik bir panda")
                );
            case 2:
                return new Soru(
                        "Küçük bir mucit oldun ve " + sec("konuşan sırt çantası", "uçan kaykay", "ödevlere yardım eden sevimli robot", "istediğin meyveyi çıkaran sihirli ağaç", "kendi kendine toplayan oyuncak kutusu")
                                + " icat ettin! Adı ne olsun?",
                        sec("Süper Yıldız 3000", "Neşeli Kaşif"),
                        sec("Gökkuşağı Turbo", "Minik Dahi"),
                        sec("Roket Kardeş", "Sihirli Dost"),
                        sec("Galaksi Kahramanı", "Şimşek Oyuncak")
                );
            case 3:
                return new Soru(
                        sec("Parkta yeni bir çocuk tek başına oturuyor", "Arkadaşının oyuncağı kırıldığı için üzülmüş", "Sınıfta biri kalemini unutmuş", "Kardeşin seninle oyun oynamak istiyor")
                                + ". Böyle bir anda sen ne yaparsın?",
                        sec("Yanına gidip gülümser ve birlikte oynamaya davet ederim", "Kendi eşyamı paylaşıp onu mutlu ederim"),
                        sec("Ona komik bir şaka yapıp yüzünü güldürürüm", "Birlikte yeni ve çok eğlenceli bir oyun uydururuz"),
                        sec("Ona yardım edip takım arkadaşı olurum", "Güzel bir resim çizip ona hediye ederim"),
                        sec("Elinden tutup herkesle tanıştırırım", "En sevdiğim oyunu onunla sırayla oynarım")
                );
            case 4:
                return new Soru(
                        "Karşına " + sec("altın renkli gizli bir kapı", "yıldızlarla parlayan bir geçit", "dev bir ağacın içindeki merdiven", "masal kitabının içindeki portal")
                                + " çıktı! Nereye gitmek istersin?",
                        sec("Çikolata nehirleri ve şeker bulutları diyarına", "Konuşan oyuncakların yaşadığı eğlence şehrine"),
                        sec("Uzaylılarla futbol oynanan gezegene", "Dev trambolinlerle dolu zıplama adasına"),
                        sec("Rengârenk kelebeklerin dans ettiği bahçeye", "Korsan gemisiyle hazine aranan masal denizine"),
                        sec("Her mevsim kar yağan kardan adam krallığına", "Süper kahraman okulu olan gökyüzü kalesine")
                );
            default:
                return new Soru(
                        sec("Yağmurlu bir hafta sonunda", "Güneşli bir tatil sabahında", "Ailece oyun akşamında", "Doğum günü partinde")
                                + " en çok hangi oyun seni mutlu eder?",
                        sec("Evde battaniyelerden gizli kale kurmak", "Birlikte resim yapıp kendi masalımızı yazmak"),
                        sec("Müzik açıp komik dans yarışması yapmak", "Saklambaç veya hazine avı oynamak"),
                        sec("Legolarla kocaman bir uzay üssü inşa etmek", "Hayvan taklitleri yapıp kim bilecek oynamak"),
                        sec("Kağıttan en uzağa giden uçağı yarıştırmak", "Birlikte kurabiye yapıp çizgi film izlemek")
                );
        }
    }

    private void sayaciBaslat() {
        if (aktifKategori == KAT_COCUK) {
            txtSure.setTextColor(Color.parseColor("#0284C7"));
        } else {
            txtSure.setTextColor(Color.parseColor("#FFD166"));
        }

        geriSayim = new CountDownTimer(60000, 1000) {
            @Override
            public void onTick(long kalanMilisaniye) {
                long saniye = (kalanMilisaniye / 1000) + 1;
                txtSure.setText("⏱ " + saniye + " sn");

                if (saniye <= 25) {
                    txtSure.setTextColor(Color.parseColor("#FF4D6D"));
                    txtUyari.setVisibility(View.VISIBLE);
                }
            }

            @Override
            public void onFinish() {
                txtSure.setText("⏱ 0 sn");
                sureDolanSoruSayisi++;
                cevaplananSoru++;

                if (aktifKategori == KAT_COCUK) {
                    if (!isFinishing() && !isDestroyed()) {
                        new AlertDialog.Builder(MainActivity.this)
                                .setTitle("Süre Doldu! ⏰")
                                .setMessage("Çok derin hayallere daldın minik kaşif! Hadi sıradaki eğlenceli soruya geçelim! 🌟")
                                .setCancelable(false)
                                .setPositiveButton("Devam Et", (dialog, which) -> siradakiSinirsizSoruyuYukle())
                                .show();
                    }
                } else {
                    toplamPuan += 10;
                    if (!isFinishing() && !isDestroyed()) {
                        new AlertDialog.Builder(MainActivity.this)
                                .setTitle("Süre Doldu! 🚨")
                                .setMessage("60 saniyedir ilişkin için bu kadar çok düşünüyorsan toksik olan sensin! 😂\n\n(+10 Toksiklik Puanı eklendi)")
                                .setCancelable(false)
                                .setPositiveButton("Kabul Ediyorum, Devam Et", (dialog, which) -> siradakiSinirsizSoruyuYukle())
                                .show();
                    }
                }
            }
        }.start();
    }

    private void cevabiIsle(int secilenIndex) {
        if (geriSayim != null) {
            geriSayim.cancel();
        }
        toplamPuan += mevcutSoruObj.secenekler.get(secilenIndex).puan;
        cevaplananSoru++;
        siradakiSinirsizSoruyuYukle();
    }

    private void sonucuGoster() {
        if (geriSayim != null) {
            geriSayim.cancel();
        }

        quizEkrani.setVisibility(View.GONE);
        sonucEkrani.setVisibility(View.VISIBLE);
        animasyonlaGoster(sonucEkrani);

        int maksimumPuan = Math.max(1, cevaplananSoru) * 10;
        int yuzde = Math.min(100, (toplamPuan * 100) / maksimumPuan);

        if (aktifKategori == KAT_COCUK) {
            int eglencePuani = 88 + random.nextInt(13);
            txtSonucEtiket.setText("HAYAL GÜCÜ ENERJİSİ (" + cevaplananSoru + " SORU)");
            txtSonucYuzde.setText("%" + eglencePuani);
            txtSonucYuzde.setTextColor(Color.parseColor("#FF7B00"));

            if (yuzde <= 35) {
                txtSonucBaslik.setText("🌟 SÜPER KAŞİF 🌟");
                txtSonucBaslik.setTextColor(Color.parseColor("#0284C7"));
                txtSonucYorum.setText("Harikasın! Çok meraklı, yardımsever ve cesur bir kaşifsin. Seninle oyun oynamak dünyanın en eğlenceli şeyi!");
            } else if (yuzde <= 70) {
                txtSonucBaslik.setText("🚀 NEŞELİ MUCİT 🚀");
                txtSonucBaslik.setTextColor(Color.parseColor("#16A34A"));
                txtSonucYorum.setText("Kafanda harika fikirler ve süper icatlar var! Yaratıcılığınla her oyunu büyük bir maceraya çeviriyorsun.");
            } else {
                txtSonucBaslik.setText("🦄 HAYAL GÜCÜ ŞAMPİYONU 🦄");
                txtSonucBaslik.setTextColor(Color.parseColor("#9333EA"));
                txtSonucYorum.setText("Sınırsız bir hayal gücün var! Masallar, uzay yolculukları ve kahkahalar senin süper gücün!");
            }
            return;
        }

        txtSonucEtiket.setText("TOKSİKLİK ORANI (" + cevaplananSoru + " SORU)");
        txtSonucYuzde.setText("%" + yuzde);
        txtSonucYuzde.setTextColor(Color.parseColor("#FFD166"));

        String yorum;
        if (yuzde <= 30) {
            txtSonucBaslik.setText("YEŞİL BAYRAK");
            txtSonucBaslik.setTextColor(Color.parseColor("#06D6A0"));
            yorum = "Güvenli bölge! İletişimi sağlıklı, sınırlarına saygılı ve huzurlu bir ortam. Bu dengeyi mutlaka koru.";
        } else if (yuzde <= 65) {
            txtSonucBaslik.setText("SARI BAYRAK");
            txtSonucBaslik.setTextColor(Color.parseColor("#FFD166"));
            yorum = "Ufak manipülasyon, kıskançlık veya sınır ihlali sinyalleri var. Hemen kopmana gerek yok ama sınırlarını net çizmekte fayda var.";
        } else {
            txtSonucBaslik.setText("KIRMIZI BAYRAK ALARMI");
            txtSonucBaslik.setTextColor(Color.parseColor("#FF4D6D"));
            yorum = "Yüksek toksiklik tespit edildi! Drama, baskı ve enerji sömürüsü zirvede. Kendi psikolojini korumak için araya acilen mesafe koy.";
        }

        if (sureDolanSoruSayisi > 0) {
            yorum += "\n\nNot: " + sureDolanSoruSayisi + " soruda 60 saniye düşünüp süreyi doldurdun; biraz da kendine mi baksan? 😂";
        }

        txtSonucYorum.setText(yorum);
    }

    private void hafizaTahtasiniOlustur() {
        hafizaGrid.removeAllViews();
        int idx = 0;
        for (int satir = 0; satir < 4; satir++) {
            LinearLayout row = new LinearLayout(this);
            row.setOrientation(LinearLayout.HORIZONTAL);
            row.setWeightSum(4);
            LinearLayout.LayoutParams rowParams = new LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.MATCH_PARENT,
                    LinearLayout.LayoutParams.WRAP_CONTENT
            );
            rowParams.bottomMargin = dp(8);
            row.setLayoutParams(rowParams);

            for (int sutun = 0; sutun < 4; sutun++) {
                final int kartIndex = idx;
                AppCompatButton btn = new AppCompatButton(this);
                LinearLayout.LayoutParams p = new LinearLayout.LayoutParams(0, dp(74), 1f);
                p.setMargins(dp(4), dp(2), dp(4), dp(2));
                btn.setLayoutParams(p);
                btn.setText("❓");
                btn.setTextSize(26);
                btn.setPadding(0, 0, 0, 0);
                btn.setOnClickListener(v -> hafizaKartinaTiklandi(kartIndex));
                hafizaButonlari[idx] = btn;
                row.addView(btn);
                idx++;
            }
            hafizaGrid.addView(row);
        }
    }

    private void hafizaOyununuAc() {
        if (geriSayim != null) {
            geriSayim.cancel();
        }
        hareketliArkaPlanBaslat(
                "#14532D", "#1E3A8A", "#7E22CE", "#0F766E",
                new String[]{"🧠", "🤡", "🦄", "🍕", "🦖", "🔥", "🎉", "😎"}
        );

        btnMenuDonHafiza.setBackground(cerceveliKutu("#CC1E293B", "#86EFAC", 50, 1));
        txtHafizaHamle.setBackground(cerceveliKutu("#CC1E293B", "#86EFAC", 50, 1));
        txtHafizaEslesme.setBackground(cerceveliKutu("#CC1E293B", "#86EFAC", 50, 1));
        txtHafizaDurum.setBackground(cerceveliKutu("#CC1E293B", "#FDE047", 16, 2));
        btnHafizaYeni.setBackground(yatayKart("#16A34A", "#84CC16", 16));

        anaMenuEkrani.setVisibility(View.GONE);
        quizEkrani.setVisibility(View.GONE);
        sonucEkrani.setVisibility(View.GONE);
        hafizaEkrani.setVisibility(View.VISIBLE);
        animasyonlaGoster(hafizaEkrani);

        hafizaOyununuBaslat();
    }

    private void hafizaOyununuBaslat() {
        hafizaHandler.removeCallbacksAndMessages(null);
        ilkSecim = -1;
        ikinciSecim = -1;
        hafizaKilitli = false;
        hamleSayisi = 0;
        eslesmeSayisi = 0;

        List<String> tumEmojiler = new ArrayList<>();
        Collections.addAll(tumEmojiler, "🤡", "🚩", "🦄", "🍕", "🦖", "🐍", "🩴", "👻", "🔥", "😎", "👽", "🐙");
        Collections.shuffle(tumEmojiler);

        hafizaKartlari.clear();
        for (int i = 0; i < 8; i++) {
            hafizaKartlari.add(tumEmojiler.get(i));
            hafizaKartlari.add(tumEmojiler.get(i));
        }
        Collections.shuffle(hafizaKartlari);

        for (int i = 0; i < 16; i++) {
            eslesenKartlar[i] = false;
            hafizaButonlari[i].setText("❓");
            hafizaButonlari[i].setBackground(cerceveliKutu("#CC1E293B", "#38BDF8", 16, 2));
            hafizaButonlari[i].setEnabled(true);
        }

        txtHafizaHamle.setText("Hamle: 0");
        txtHafizaEslesme.setText("Eşleşme: 0 / 8");
        txtHafizaDurum.setText("İki kart aç, aynı emojileri yakala! 🧠");
    }

    private void hafizaKartinaTiklandi(int index) {
        if (hafizaKilitli || eslesenKartlar[index] || index == ilkSecim) {
            return;
        }

        hafizaButonlari[index].setText(hafizaKartlari.get(index));
        hafizaButonlari[index].setBackground(cerceveliKutu("#F2FFFFFF", "#FACC15", 16, 2));

        if (ilkSecim == -1) {
            ilkSecim = index;
            return;
        }

        ikinciSecim = index;
        hamleSayisi++;
        txtHafizaHamle.setText("Hamle: " + hamleSayisi);

        if (hafizaKartlari.get(ilkSecim).equals(hafizaKartlari.get(ikinciSecim))) {
            eslesenKartlar[ilkSecim] = true;
            eslesenKartlar[ikinciSecim] = true;
            hafizaButonlari[ilkSecim].setBackground(cerceveliKutu("#CC16A34A", "#BBF7D0", 16, 2));
            hafizaButonlari[ikinciSecim].setBackground(cerceveliKutu("#CC16A34A", "#BBF7D0", 16, 2));
            eslesmeSayisi++;
            txtHafizaEslesme.setText("Eşleşme: " + eslesmeSayisi + " / 8");
            txtHafizaDurum.setText(sec("Helal! Beyin ışıl ışıl çalışıyor! 🔥", "Tam isabet! Eski mesajları da böyle hatırlıyorsun kesin 😂", "Süper eşleşme! Devam et! 🚀"));
            ilkSecim = -1;
            ikinciSecim = -1;

            if (eslesmeSayisi == 8) {
                String yorum = hamleSayisi <= 12
                        ? "Fil hafızası! Hiçbir şeyi unutmuyorsun, senden korkulur! 🧠🔥"
                        : (hamleSayisi <= 18
                        ? "Gayet iyi! Ne çok unuttun ne çok zorlandın! 😎"
                        : "Biraz balık hafızası sezdik ama pes etmeyip bitirdin! 😂🐟");

                new AlertDialog.Builder(MainActivity.this)
                        .setTitle("Tebrikler! 🎉")
                        .setMessage("Oyunu " + hamleSayisi + " hamlede bitirdin!\n\n" + yorum)
                        .setPositiveButton("Tekrar Oyna", (d, w) -> hafizaOyununuBaslat())
                        .setNegativeButton("Ana Menü", (d, w) -> anaMenuyeDon())
                        .show();
            }
        } else {
            hafizaKilitli = true;
            txtHafizaDurum.setText(sec("Olmadı be, hemen unuttun mu? 🤡", "Yaklaştın ama tutmadı 😂", "Balık hafızası alarmı! Tekrar dene 🐟"));
            final int a = ilkSecim;
            final int b = ikinciSecim;
            hafizaHandler.postDelayed(() -> {
                hafizaButonlari[a].setText("❓");
                hafizaButonlari[b].setText("❓");
                hafizaButonlari[a].setBackground(cerceveliKutu("#CC1E293B", "#38BDF8", 16, 2));
                hafizaButonlari[b].setBackground(cerceveliKutu("#CC1E293B", "#38BDF8", 16, 2));
                ilkSecim = -1;
                ikinciSecim = -1;
                hafizaKilitli = false;
            }, 650);
        }
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (geriSayim != null) {
            geriSayim.cancel();
        }
        if (arkaPlanAnimator != null) {
            arkaPlanAnimator.cancel();
        }
        for (ObjectAnimator a : emojiAnimatorleri) {
            a.cancel();
        }
        hafizaHandler.removeCallbacksAndMessages(null);
    }
}