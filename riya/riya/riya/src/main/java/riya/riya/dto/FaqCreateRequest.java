package riya.riya.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/**
 * Admin form payload for adding a new FAQ item.
 */
public class FaqCreateRequest {

    @NotBlank(message = "Category is required.")
    @Size(max = 60)
    private String category = "Estimation";

    @NotBlank(message = "Question is required.")
    @Size(max = 255)
    private String question;

    @NotBlank(message = "Answer is required.")
    private String answer;

    public String getCategory() {
        return category;
    }

    public void setCategory(String category) {
        this.category = category;
    }

    public String getQuestion() {
        return question;
    }

    public void setQuestion(String question) {
        this.question = question;
    }

    public String getAnswer() {
        return answer;
    }

    public void setAnswer(String answer) {
        this.answer = answer;
    }
}
