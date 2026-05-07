package com.deakin.lostandfound;

import android.app.DatePickerDialog;
import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.text.TextUtils;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.RadioGroup;
import android.widget.Spinner;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;

import java.io.File;
import java.io.FileOutputStream;
import java.io.InputStream;
import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Locale;

/**
 * Form for creating a new Lost / Found advert.
 *
 * In addition to the basic fields from the wireframe, this screen handles the
 * three subtask requirements:
 *   - lets the user pick a category from a Spinner
 *   - lets the user attach an image (mandatory before save)
 *   - stamps the advert with the current time on save
 */
public class CreateAdvertActivity extends AppCompatActivity {

    private RadioGroup rgPostType;
    private EditText etName, etPhone, etDescription, etDate, etLocation;
    private Spinner spinnerCategory;
    private ImageView imgPreview;
    private Button btnPickImage, btnSave;

    // Holds the image once the user has actually picked one.
    private Uri pickedImageUri = null;
    private String savedImagePath = null;

    private final ActivityResultLauncher<String> imagePickerLauncher =
            registerForActivityResult(new ActivityResultContracts.GetContent(),
                    new androidx.activity.result.ActivityResultCallback<Uri>() {
                        @Override
                        public void onActivityResult(Uri uri) {
                            if (uri != null) {
                                pickedImageUri = uri;
                                imgPreview.setImageURI(uri);
                                imgPreview.setVisibility(View.VISIBLE);
                            }
                        }
                    });

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_create_advert);

        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setTitle(R.string.create_new_advert);
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        }

        rgPostType      = findViewById(R.id.rgPostType);
        etName          = findViewById(R.id.etName);
        etPhone         = findViewById(R.id.etPhone);
        etDescription   = findViewById(R.id.etDescription);
        etDate          = findViewById(R.id.etDate);
        etLocation      = findViewById(R.id.etLocation);
        spinnerCategory = findViewById(R.id.spinnerCategory);
        imgPreview      = findViewById(R.id.imgPreview);
        btnPickImage    = findViewById(R.id.btnPickImage);
        btnSave         = findViewById(R.id.btnSave);

        // Populate the category Spinner from the string-array I defined in res.
        ArrayAdapter<CharSequence> adapter = ArrayAdapter.createFromResource(
                this,
                R.array.categories,
                android.R.layout.simple_spinner_item
        );
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerCategory.setAdapter(adapter);

        // Tapping the date field opens a DatePickerDialog so the user doesn't
        // have to type the date manually.
        etDate.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                showDatePicker();
            }
        });

        btnPickImage.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                imagePickerLauncher.launch("image/*");
            }
        });

        btnSave.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                attemptSave();
            }
        });
    }

    private void showDatePicker() {
        Calendar cal = Calendar.getInstance();
        DatePickerDialog dialog = new DatePickerDialog(
                this,
                new DatePickerDialog.OnDateSetListener() {
                    @Override
                    public void onDateSet(android.widget.DatePicker view, int year, int month, int day) {
                        // Months are 0-indexed in Calendar, so + 1 for display
                        String formatted = String.format(Locale.getDefault(),
                                "%02d/%02d/%04d", day, month + 1, year);
                        etDate.setText(formatted);
                    }
                },
                cal.get(Calendar.YEAR),
                cal.get(Calendar.MONTH),
                cal.get(Calendar.DAY_OF_MONTH)
        );
        dialog.show();
    }

    /**
     * Runs through the form, validates each piece, copies the image into the
     * app's private storage so we still have it after the picker URI expires,
     * and pushes everything into SQLite.
     */
    private void attemptSave() {
        String postType = rgPostType.getCheckedRadioButtonId() == R.id.rbFound ? "Found" : "Lost";
        String name        = etName.getText().toString().trim();
        String phone       = etPhone.getText().toString().trim();
        String description = etDescription.getText().toString().trim();
        String date        = etDate.getText().toString().trim();
        String location    = etLocation.getText().toString().trim();
        String category    = spinnerCategory.getSelectedItem().toString();

        // Basic validation - I'd love a fancier setup with TextInputLayout
        // errors, but for this assignment Toasts are enough.
        if (TextUtils.isEmpty(name)) {
            etName.setError("Please enter a name for the item");
            etName.requestFocus();
            return;
        }
        if (TextUtils.isEmpty(phone)) {
            etPhone.setError("Phone number is required");
            etPhone.requestFocus();
            return;
        }
        if (TextUtils.isEmpty(description)) {
            etDescription.setError("Add a quick description");
            etDescription.requestFocus();
            return;
        }
        if (TextUtils.isEmpty(date)) {
            Toast.makeText(this, "Pick a date", Toast.LENGTH_SHORT).show();
            return;
        }
        if (TextUtils.isEmpty(location)) {
            etLocation.setError("Where was it lost / found?");
            etLocation.requestFocus();
            return;
        }
        if (pickedImageUri == null) {
            // Subtask requirement - image upload is mandatory
            Toast.makeText(this, "An image is required for every post",
                    Toast.LENGTH_SHORT).show();
            return;
        }

        // Copy the picked image into our own files dir. If we kept the
        // content:// URI directly, it could become invalid if the user clears
        // their gallery cache or revokes permission.
        savedImagePath = copyImageToInternalStorage(pickedImageUri);
        if (savedImagePath == null) {
            Toast.makeText(this, "Couldn't save the image, please try again",
                    Toast.LENGTH_SHORT).show();
            return;
        }

        long now = System.currentTimeMillis();

        Item item = new Item(
                0, postType, name, phone, description,
                date, location, category, savedImagePath, now
        );

        DatabaseHelper db = new DatabaseHelper(this);
        long newId = db.insertItem(item);

        if (newId != -1) {
            Toast.makeText(this, "Advert saved", Toast.LENGTH_SHORT).show();
            // Bounce back to the list screen so the user can see their post.
            Intent i = new Intent(this, ListItemsActivity.class);
            i.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP);
            startActivity(i);
            finish();
        } else {
            Toast.makeText(this, "Something went wrong while saving",
                    Toast.LENGTH_SHORT).show();
        }
    }

    /**
     * Copies the image from the content URI returned by the picker into the
     * app's internal files directory and hands back the absolute path.
     */
    private String copyImageToInternalStorage(Uri sourceUri) {
        try {
            InputStream in = getContentResolver().openInputStream(sourceUri);
            if (in == null) return null;

            File dir = new File(getFilesDir(), "advert_images");
            if (!dir.exists() && !dir.mkdirs()) {
                return null;
            }
            String fileName = "img_" + System.currentTimeMillis() + ".jpg";
            File outFile = new File(dir, fileName);
            FileOutputStream out = new FileOutputStream(outFile);

            byte[] buffer = new byte[4096];
            int read;
            while ((read = in.read(buffer)) != -1) {
                out.write(buffer, 0, read);
            }
            out.flush();
            out.close();
            in.close();
            return outFile.getAbsolutePath();
        } catch (Exception e) {
            e.printStackTrace();
            return null;
        }
    }

    @Override
    public boolean onSupportNavigateUp() {
        finish();
        return true;
    }
}
