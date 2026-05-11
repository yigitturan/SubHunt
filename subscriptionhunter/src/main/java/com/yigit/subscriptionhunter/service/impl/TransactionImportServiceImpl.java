package com.yigit.subscriptionhunter.service.impl;

import com.yigit.subscriptionhunter.entity.TransactionRecord;
import com.yigit.subscriptionhunter.repository.ITransactionRecordRepository;
import com.yigit.subscriptionhunter.service.ITransactionImportService;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

@Service
public class TransactionImportServiceImpl implements ITransactionImportService {

    // service class i db ye direk sql yazarak gitmiyor, repository uzerinden gidiyor
    private final ITransactionRecordRepository transactionRecordRepository;

    public TransactionImportServiceImpl(ITransactionRecordRepository transactionRecordRepository) {
        this.transactionRecordRepository = transactionRecordRepository;
    }


    //Kullanıcının yüklediği CSV dosyasını al → satır satır oku →
    // her satırı TransactionRecord nesnesine çevir → database’e kaydet → kaydedilenleri liste olarak geri döndür.
    @Override
    public List<TransactionRecord> importCsv(MultipartFile file) {

        //Burada boş bir liste oluşturuyoruz. - cvs icinden birden fazla islem olabilir (netflix,spotify..)
        List<TransactionRecord> savedTransactions = new ArrayList<>();

        try {
            //cvs dosyasini oku
            BufferedReader reader = new BufferedReader( // dosyayi satir satir okumamizi saglar
                    new InputStreamReader(file.getInputStream()) // icerigi akisa cagir
            );

            String line; // okunan her satiri gecici olarak tutan degisken
            boolean isFirstLine = true; // ilk satir genelde baslik satiridir csv icin - atla

            //dosyayi satir satir okuyan dongu
            while ((line = reader.readLine()) != null) {

                if (isFirstLine) {
                    isFirstLine = false;
                    continue;
                }

                // csv satirini virgule gore parcala
                String[] values = line.split(",");
                //csv den gelen tarih string ama entityde tarih alanimiz LocalDate , ceviri yapiyoruz
                LocalDate transactionDate = LocalDate.parse(values[0]);
                // satirdaki ikinci kolonu aliyoruz odeme yapilan yer
                String merchantName = values[1];
                //csv den gelen tutar string gelir ama entityde bigdecimal , ceviri yapiyoruz
                BigDecimal amount = new BigDecimal(values[2]);
                // dorduncu kolonu aciklama olarak aliyoruz
                String description = values[3];

                //csv satirindan bir java esnesi olusturuyoruz
                TransactionRecord transactionRecord = new TransactionRecord(
                        transactionDate,
                        merchantName,
                        amount,
                        description
                );
                // az once olusturulan nesne simdi dbye kaydediliyor , save ile
                TransactionRecord savedTransaction =
                        transactionRecordRepository.save(transactionRecord);
                // db ye kaydedilen transaction i listeye ekliyoruz
                savedTransactions.add(savedTransaction);
            }
            // eger yukaridaki islemlerden biri eksik ise hata at
        } catch (Exception e) {
            throw new RuntimeException("CSV dosyasi okunurken hata olustu: " + e.getMessage());
        }
        // methodun sonunda kaydedilen butun transaction kayitlarini donduruyoruz
        return savedTransactions;
    }
}