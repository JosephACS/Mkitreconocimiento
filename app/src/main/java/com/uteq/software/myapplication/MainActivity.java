package com.uteq.software.myapplication;

import android.Manifest;
import android.annotation.SuppressLint;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.drawable.BitmapDrawable;
import android.os.Bundle;
import android.provider.MediaStore;
import android.view.View;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.google.android.gms.tasks.OnFailureListener;
import com.google.android.gms.tasks.OnSuccessListener;
import com.google.mlkit.vision.barcode.BarcodeScanner;
import com.google.mlkit.vision.barcode.BarcodeScanning;
import com.google.mlkit.vision.barcode.common.Barcode;
import com.google.mlkit.vision.common.InputImage;
import com.google.mlkit.vision.face.Face;
import com.google.mlkit.vision.face.FaceDetection;
import com.google.mlkit.vision.face.FaceDetector;
import com.google.mlkit.vision.face.FaceDetectorOptions;
import com.google.mlkit.vision.label.ImageLabel;
import com.google.mlkit.vision.label.ImageLabeler;
import com.google.mlkit.vision.label.ImageLabeling;
import com.google.mlkit.vision.label.defaults.ImageLabelerOptions;
import com.google.mlkit.vision.text.Text;
import com.google.mlkit.vision.text.TextRecognition;
import com.google.mlkit.vision.text.TextRecognizer;
import com.google.mlkit.vision.text.latin.TextRecognizerOptions;

import java.io.IOException;
import java.util.List;

public class MainActivity extends AppCompatActivity implements OnSuccessListener<Text>,
        OnFailureListener{
    public static int REQUEST_CAMERA = 111;
    public static int REQUEST_GALLERY = 222;
    Bitmap mSelectedImage;
    BarcodeScanner scanner = BarcodeScanning.getClient();

    TextView txtResults;
    ImageView mImageView;


    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_main);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });
        txtResults =findViewById(R.id.txtresults);

        mImageView = findViewById(R.id.image_view);

        if(checkSelfPermission(Manifest.permission.CAMERA) !=
                PackageManager.PERMISSION_GRANTED)
            requestPermissions(new String[]{Manifest.permission.CAMERA},100);

    }
    public void abrirGaleria (View view){
        Intent i = new Intent(Intent.ACTION_PICK,
                android.provider.MediaStore.Images.Media.EXTERNAL_CONTENT_URI);
        startActivityForResult(i, REQUEST_GALLERY);
    }
    public void abrirCamera (View view){
        Intent intent = new Intent(MediaStore.ACTION_IMAGE_CAPTURE);
        startActivityForResult(intent, REQUEST_CAMERA);
    }
    public void QRcodes(View  v) {
        if (mSelectedImage == null) {
            Toast.makeText(this, "Seleccione una imagen primero", Toast.LENGTH_SHORT).show();
            return;
        }
        txtResults.setText("");
        InputImage image = InputImage.fromBitmap(mSelectedImage, 0);

        scanner.process(image)
                .addOnSuccessListener(new OnSuccessListener<List<Barcode>>() {
                    @Override
                    public void onSuccess(List<Barcode> barcodes) {
                        if (barcodes.isEmpty()) {
                            txtResults.setText("No se detectaron códigos");
                        } else {
                            for (Barcode barcode : barcodes) {
                                // Usamos readCode para obtener la info procesada
                                txtResults.append(readCode(barcode) + "\n---\n");
                            }
                        }
                    }
                })
                .addOnFailureListener(this);
    }
    public String readCode(Barcode barcode){

        String resultado="";
        switch (barcode.getValueType()) {
            case Barcode.TYPE_WIFI:
                resultado = "ssid: " + barcode.getWifi().getSsid() + "\n" +
                        "password: " + barcode.getWifi().getPassword();
                break;
            case Barcode.TYPE_URL:
                resultado = "title: " + barcode.getUrl().getTitle() + "\n" +
                        "url: " + barcode.getUrl().getUrl();
                break;
            case Barcode.TYPE_CONTACT_INFO:
                resultado = "name: " + barcode.getContactInfo().getName().getFormattedName() + "\n" +
                        "phone: " + barcode.getContactInfo().getPhones().get(0).getNumber();
                break;
            case Barcode.TYPE_SMS:
                resultado = "message: " + barcode.getSms().getMessage() + "\n" +
                        "number: " + barcode.getSms().getPhoneNumber();
                break;
            case Barcode.TYPE_EMAIL:
                resultado = "email: " + barcode.getEmail().getAddress() + "\n" +
                        "subject: " + barcode.getEmail().getSubject() + "\n" +
                        "body: " + barcode.getEmail().getBody();
                break;
            case Barcode.TYPE_GEO:
                resultado = "lat: " + barcode.getGeoPoint().getLat() + "\n" +
                        "lng: " + barcode.getGeoPoint().getLng();
                break;

            case Barcode.TYPE_TEXT:
                resultado = "text: " + barcode.getDisplayValue();
                break;
            case Barcode.TYPE_PRODUCT:
                resultado = "product: " + barcode.getDisplayValue();
                break;
            case Barcode.TYPE_PHONE:
                resultado = "phone: " + barcode.getPhone().getNumber();
                break;
            case Barcode.TYPE_CALENDAR_EVENT:
                resultado = "event: " + barcode.getCalendarEvent().getSummary();
                break;
            case Barcode.TYPE_DRIVER_LICENSE:
                resultado = "license: " + barcode.getDriverLicense().getLicenseNumber();
                break;
            case Barcode.TYPE_UNKNOWN:
                resultado = "unknown: " + barcode.getRawValue();
                break;
            default:
                resultado = barcode.getRawValue();
                break;
        }
        return resultado;
    }



    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (resultCode == RESULT_OK && null != data) {
            try {
                if (requestCode == REQUEST_CAMERA)
                    mSelectedImage = (Bitmap) data.getExtras().get("data");
                else
                    mSelectedImage = MediaStore.Images.Media.getBitmap(getContentResolver(), data.getData());
                mImageView.setImageBitmap(mSelectedImage);
            } catch (IOException e) {
                throw new RuntimeException(e);
            }
        }
    }
    @Override
    public void onSuccess(Text text) {
        List<Text.TextBlock> blocks = text.getTextBlocks();
        String resultados="";
        if (blocks.size() == 0) {
            resultados = "No hay Texto";
        }else{
            for (int i = 0; i < blocks.size(); i++) {
                List<Text.Line> lines = blocks.get(i).getLines();
                for (int j = 0; j < lines.size(); j++) {
                    List<Text.Element> elements = lines.get(j).getElements();
                    for (int k = 0; k < elements.size(); k++) {
                        resultados = resultados + elements.get(k).getText() + " ";
                    }
                }
            }
            resultados=resultados + "\n";
        }
        txtResults.setText(resultados);
    }

    @Override
    public void onFailure(@NonNull Exception e) {
        txtResults.setText("Error al procesar imagen");
    }
    public void Rostrosfx(View v) {
        if (mSelectedImage == null) {
            Toast.makeText(this, "Seleccione una imagen primero", Toast.LENGTH_SHORT).show();
            return;
        }
        InputImage image = InputImage.fromBitmap(mSelectedImage, 0);
        FaceDetectorOptions options =
                new FaceDetectorOptions.Builder()
                        .setPerformanceMode(FaceDetectorOptions.PERFORMANCE_MODE_ACCURATE)
                        .setContourMode(FaceDetectorOptions.CONTOUR_MODE_ALL)
                        .build();
        FaceDetector detector = FaceDetection.getClient(options);
        detector.process(image)
                .addOnSuccessListener(new OnSuccessListener<List<Face>>() {
                    @Override
                    public void onSuccess(List<Face> faces) {
                        if (faces.size() == 0) {
                            txtResults.setText("No Hay rostros");
                        }else{
                            txtResults.setText("Hay " + faces.size() + " rostro(s)");
                        }
                        BitmapDrawable drawable = (BitmapDrawable) mImageView.getDrawable();
                        Bitmap bitmap = drawable.getBitmap().copy(Bitmap.Config.ARGB_8888,true);
                        Canvas canvas = new Canvas(bitmap);
                        Paint paint = new Paint();
                        paint.setColor(Color.RED);
                        paint.setStrokeWidth(5);
                        paint.setStyle(Paint.Style.STROKE);
                        for (Face rostro:faces) {
                            canvas.drawRect(rostro.getBoundingBox(), paint);
                        }
                        mImageView.setImageBitmap(bitmap);
                    }
                })
                .addOnFailureListener(this);
    }
    public void Labeling(View v) {
        if (mSelectedImage == null) {
            Toast.makeText(this, "Seleccione una imagen primero", Toast.LENGTH_SHORT).show();
            return;
        }
        InputImage image = InputImage.fromBitmap(mSelectedImage, 0);
        ImageLabeler labeler = ImageLabeling.getClient(ImageLabelerOptions.DEFAULT_OPTIONS);
        labeler.process(image)
                .addOnSuccessListener(new OnSuccessListener<List<ImageLabel>>() {
                    @Override
                    public void onSuccess(List<ImageLabel> labels) {
                        String resultados = "";
                        for (ImageLabel label : labels)
                            resultados = resultados + label.getText() + " " + label.getConfidence() + "%\n";
                        txtResults.setText(resultados);
                    }
                })
                .addOnFailureListener(this);
    }

    public void OCRfx(View v) {
        if (mSelectedImage == null) {
            Toast.makeText(this, "Seleccione una imagen primero", Toast.LENGTH_SHORT).show();
            return;
        }
        InputImage image = InputImage.fromBitmap(mSelectedImage, 0);
        TextRecognizer recognizer = TextRecognition.getClient(TextRecognizerOptions.DEFAULT_OPTIONS);
        recognizer.process(image)
                .addOnSuccessListener(this)
                .addOnFailureListener(this);
    }

    public void PlacaCarrofx(View v) {
        if (mSelectedImage == null) {
            Toast.makeText(this, "Seleccione una imagen primero", Toast.LENGTH_SHORT).show();
            return;
        }
        InputImage image = InputImage.fromBitmap(mSelectedImage, 0);
        TextRecognizer recognizer = TextRecognition.getClient(TextRecognizerOptions.DEFAULT_OPTIONS);
        recognizer.process(image)
                .addOnSuccessListener(new OnSuccessListener<Text>() {
                    @Override
                    public void onSuccess(Text visionText) {
                        String resultados = "Placa detectada:\n";
                        boolean found = false;
                        for (Text.TextBlock block : visionText.getTextBlocks()) {
                            for (Text.Line line : block.getLines()) {
                                String text = line.getText().replaceAll("\\s+", "").toUpperCase();
                                // Formato típico de placa (3 letras y 3-4 números)
                                if (text.matches("^[A-Z]{3}-?\\d{3,4}$")) {
                                    resultados += "Texto: " + line.getText() + "\n";
                                    resultados += "Caja: " + line.getBoundingBox().toString() + "\n";
                                    found = true;
                                }
                            }
                        }
                        if (!found) resultados = "No se detectó placa con formato ABC-1234";
                        txtResults.setText(resultados);
                    }
                })
                .addOnFailureListener(this);
    }
}