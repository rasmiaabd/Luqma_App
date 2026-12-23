package com.example.luqma_app;

import android.graphics.Color;
import android.net.Uri;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.View;
import android.view.ViewGroup;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.ImageView;
import android.widget.ProgressBar;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AppCompatActivity;

import com.bumptech.glide.Glide;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.checkbox.MaterialCheckBox;
import com.google.android.material.imageview.ShapeableImageView;
import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;

public class AddRecipeActivity extends AppCompatActivity {

    public static final String EXTRA_RECIPE_ID = "recipe_id";
    public static final String EXTRA_RECIPE = "recipe";

    private static final String[] CATEGORIES = {"Choose category", "Sweet", "Savory"};
    private static final int HINT_GRAY = Color.parseColor("#757575");

    private TextInputLayout titleInputLayout, prepTimeInputLayout,
            ingredientsInputLayout, stepsInputLayout, videoInputLayout;
    private TextInputEditText recipeTitleEt, recipePrepTimeEt, recipeDescriptionEt,
            recipeIngredientsEt, recipeStepsEt, recipeVideoUrlEt;
    private Spinner recipeCategorySpinner;
    private MaterialCheckBox budgetCb;
    private ShapeableImageView recipeImageView;
    private TextView imageErrorTv, categoryErrorTv;
    private MaterialButton submitRecipeBt;
    private ProgressBar savingPb;
    private String saveButtonText;

    private Uri imageUri;
    private String recipeId;

    private final ActivityResultLauncher<String> pickImage =
            registerForActivityResult(new ActivityResultContracts.GetContent(), uri -> {
                if (uri != null) {
                    imageUri = uri;
                    recipeImageView.setScaleType(ImageView.ScaleType.CENTER_CROP);
                    recipeImageView.setImageURI(uri);
                    imageErrorTv.setVisibility(View.GONE);
                }
            });

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_add_recipe);

        titleInputLayout = findViewById(R.id.titleInputLayout);
        prepTimeInputLayout = findViewById(R.id.prepTimeInputLayout);
        ingredientsInputLayout = findViewById(R.id.ingredientsInputLayout);
        stepsInputLayout = findViewById(R.id.stepsInputLayout);
        videoInputLayout = findViewById(R.id.videoInputLayout);
        recipeTitleEt = findViewById(R.id.recipeTitleEt);
        recipePrepTimeEt = findViewById(R.id.recipePrepTimeEt);
        recipeDescriptionEt = findViewById(R.id.recipeDescriptionEt);
        recipeIngredientsEt = findViewById(R.id.recipeIngredientsEt);
        recipeStepsEt = findViewById(R.id.recipeStepsEt);
        recipeVideoUrlEt = findViewById(R.id.recipeVideoUrlEt);
        recipeCategorySpinner = findViewById(R.id.recipeCategorySpinner);
        budgetCb = findViewById(R.id.budgetCb);
        recipeImageView = findViewById(R.id.recipeImageView);
        imageErrorTv = findViewById(R.id.imageErrorTv);
        categoryErrorTv = findViewById(R.id.categoryErrorTv);
        submitRecipeBt = findViewById(R.id.submitRecipeBt);
        savingPb = findViewById(R.id.savingPb);
        TextView screenTitleTv = findViewById(R.id.screenTitleTv);
        ImageView backIv = findViewById(R.id.backIv);
        MaterialButton selectImageBt = findViewById(R.id.selectImageBt);

        setupCategorySpinner();

        recipeId = getIntent().getStringExtra(EXTRA_RECIPE_ID);
        if (recipeId != null) {
            screenTitleTv.setText("Edit Recipe");
            submitRecipeBt.setText("Save Changes");

            Recipe oldRecipe = (Recipe) getIntent().getSerializableExtra(EXTRA_RECIPE);
            if (oldRecipe != null) {
                fillForm(oldRecipe.getTitle(), oldRecipe.getCategory(), oldRecipe.getPrepTime(),
                        oldRecipe.isBudget(), oldRecipe.getDescription(), oldRecipe.getIngredients(),
                        oldRecipe.getSteps(), oldRecipe.getVideoUrl());
                Glide.with(this)
                        .load(oldRecipe.getImageUrl())
                        .placeholder(R.drawable.camera_icon)
                        .centerCrop()
                        .into(recipeImageView);
            }
        }
        saveButtonText = submitRecipeBt.getText().toString();

        clearErrorOnTyping(recipeTitleEt, titleInputLayout);
        clearErrorOnTyping(recipePrepTimeEt, prepTimeInputLayout);
        clearErrorOnTyping(recipeIngredientsEt, ingredientsInputLayout);
        clearErrorOnTyping(recipeStepsEt, stepsInputLayout);
        clearErrorOnTyping(recipeVideoUrlEt, videoInputLayout);

        selectImageBt.setOnClickListener(v -> pickImage.launch("image/*"));
        recipeImageView.setOnClickListener(v -> pickImage.launch("image/*"));
        backIv.setOnClickListener(v -> finish());
        submitRecipeBt.setOnClickListener(v -> onSaveClicked());
    }

    private void setupCategorySpinner() {
        ArrayAdapter<String> adapter = new ArrayAdapter<String>(this,
                android.R.layout.simple_spinner_item, CATEGORIES) {

            @Override
            public View getView(int position, View convertView, ViewGroup parent) {
                TextView tv = (TextView) super.getView(position, convertView, parent);
                tv.setTextColor(position == 0 ? HINT_GRAY : Color.BLACK);
                return tv;
            }

            @Override
            public View getDropDownView(int position, View convertView, ViewGroup parent) {
                TextView tv = (TextView) super.getDropDownView(position, convertView, parent);
                tv.setTextColor(position == 0 ? HINT_GRAY : Color.BLACK);
                return tv;
            }

            @Override
            public boolean isEnabled(int position) {
                return position != 0;
            }
        };
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        recipeCategorySpinner.setAdapter(adapter);

        recipeCategorySpinner.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                if (position > 0) categoryErrorTv.setVisibility(View.GONE);
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) {
            }
        });
    }

    private void onSaveClicked() {
        String title = recipeTitleEt.getText().toString().trim();
        String time = recipePrepTimeEt.getText().toString().trim();
        String description = recipeDescriptionEt.getText().toString().trim();
        String ingredients = recipeIngredientsEt.getText().toString().trim();
        String steps = recipeStepsEt.getText().toString().trim();
        String video = recipeVideoUrlEt.getText().toString().trim();
        int categoryPos = recipeCategorySpinner.getSelectedItemPosition();

        if (imageUri == null && recipeId == null) {
            imageErrorTv.setVisibility(View.VISIBLE);
            return;
        }
        if (title.isEmpty()) {
            titleInputLayout.setError("Please enter the recipe name");
            return;
        }
        if (categoryPos == 0) {
            categoryErrorTv.setVisibility(View.VISIBLE);
            return;
        }
        if (time.isEmpty() || Integer.parseInt(time) == 0) {
            prepTimeInputLayout.setError("Please enter the prep time");
            return;
        }
        if (ingredients.isEmpty()) {
            ingredientsInputLayout.setError("Please add the ingredients");
            return;
        }
        if (steps.isEmpty()) {
            stepsInputLayout.setError("Please add the steps");
            return;
        }
        if (!video.isEmpty() && !video.contains("youtube.com") && !video.contains("youtu.be")) {
            videoInputLayout.setError("Please enter a YouTube link");
            return;
        }

        String category = (categoryPos == 1) ? "sweet" : "savory";
        int prepTime = Integer.parseInt(time);
        boolean budget = budgetCb.isChecked();

        saveRecipe(title, category, prepTime, budget, description, ingredients, steps, video);
    }

    private void saveRecipe(String title, String category, int prepTime, boolean budget,
                            String description, String ingredients, String steps, String video) {
        Toast.makeText(this, "Recipe is ready to save", Toast.LENGTH_SHORT).show();    }

    public void showSaving() {
        submitRecipeBt.setText("");
        submitRecipeBt.setClickable(false);
        savingPb.setVisibility(View.VISIBLE);
    }

    public void hideSaving() {
        savingPb.setVisibility(View.GONE);
        submitRecipeBt.setText(saveButtonText);
        submitRecipeBt.setClickable(true);
    }

    public void fillForm(String title, String category, int prepTime, boolean budget,
                         String description, String ingredients, String steps, String video) {
        recipeTitleEt.setText(title);
        recipeCategorySpinner.setSelection("sweet".equals(category) ? 1 : 2);
        recipePrepTimeEt.setText(String.valueOf(prepTime));
        budgetCb.setChecked(budget);
        recipeDescriptionEt.setText(description);
        recipeIngredientsEt.setText(ingredients);
        recipeStepsEt.setText(steps);
        recipeVideoUrlEt.setText(video);
    }

    private void clearErrorOnTyping(TextInputEditText field, TextInputLayout layout) {
        field.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {
            }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                layout.setError(null);
            }

            @Override
            public void afterTextChanged(Editable s) {
            }
        });
    }
}