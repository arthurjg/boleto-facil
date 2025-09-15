package com.boletofacil;

import android.app.Activity;
import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.view.View;
import android.widget.TextView;
import android.widget.Toast;

import com.boletofacil.leitor.LeitorService;
import com.itextpdf.text.pdf.PdfReader;
import com.itextpdf.text.pdf.parser.PdfTextExtractor;

import java.io.IOException;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Objects;

public class MainActivity extends Activity {

    private LeitorService leitorService;
    private static final int PICK_PDF_FILE = 2;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);
        leitorService = new LeitorService();
    }

    @Override
    public void onActivityResult(int requestCode, int resultCode,
                                 Intent resultData) {
        if (requestCode == PICK_PDF_FILE
                && resultCode == Activity.RESULT_OK) {

            Uri uri = null;
            if (resultData != null) {
                uri = resultData.getData();

                getContentResolver().takePersistableUriPermission(
                        uri, Intent.FLAG_GRANT_READ_URI_PERMISSION);

                try {
                    List<String> fileContent = readTextFrom(uri);

                    String codigoLido = leitorService.getCodigoBarras(fileContent);

                    TextView resultTextView =
                            (TextView) findViewById(R.id.resultTextView);

                    resultTextView.setText(codigoLido);

                    showMessage("arquivo lido com sucesso.");
                } catch (IOException e) {
                    showMessage("Erro ao ler arquivo/boleto");
                }

            }
        }
    }

    private void showMessage(String msg){
        Toast.makeText(this, msg, Toast.LENGTH_LONG).show();
    }

    public void openFile(View view) {
        Intent intent = new Intent(Intent.ACTION_OPEN_DOCUMENT);
        intent.addCategory(Intent.CATEGORY_OPENABLE);
        intent.setType("application/pdf");

        // Optionally, specify a URI for the file that should appear in the
        // system file picker when it loads.
        //intent.putExtra(DocumentsContract.EXTRA_INITIAL_URI, pickerInitialUri);

        startActivityForResult(intent, PICK_PDF_FILE);
    }

    private List<String> readTextFrom(Uri uri) throws IOException {

        try (InputStream inputStream = getContentResolver().openInputStream(uri)) {
            PdfReader reader = new PdfReader(Objects.requireNonNull(inputStream));

            List<String> fileContentLines = new ArrayList<>();

            for (int i = 1; i <= reader.getNumberOfPages(); i++) {

                String textoPagina = PdfTextExtractor.getTextFromPage(reader, i);
                String[] textoLinhas = textoPagina.split("\n");
                fileContentLines.addAll(Arrays.asList(textoLinhas));

            }
            return fileContentLines;
        }
    }

}