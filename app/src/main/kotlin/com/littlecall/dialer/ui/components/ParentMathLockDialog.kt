package com.littlecall.dialer.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.littlecall.dialer.ui.MathChallenge
import com.littlecall.dialer.ui.theme.LittleCallColors

@Composable
fun ParentMathLockDialog(
    onDismiss: () -> Unit,
    onUnlocked: () -> Unit,
) {
    var challenge by remember { mutableStateOf(MathChallenge.generate()) }
    var answerInput by remember { mutableStateOf("") }
    var errorMessage by remember { mutableStateOf<String?>(null) }

    fun submit() {
        if (challenge.isCorrect(answerInput)) {
            onUnlocked()
        } else {
            errorMessage = "Not quite — try this new question."
            challenge = MathChallenge.generate()
            answerInput = ""
        }
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = LittleCallColors.SurfaceWhite,
        shape = RoundedCornerShape(28.dp),
        title = {
            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                SpiderHeroMascot(
                    mood = MascotMood.PARENT_LOCK,
                    darkBackdrop = false,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(126.dp),
                )
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = "Parents Only",
                    fontSize = 22.sp,
                    fontWeight = FontWeight.Black,
                    color = LittleCallColors.DeepInk,
                )
            }
        },
        text = {
            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                Text(
                    text = "Solve this quick addition check to open Parent Settings:",
                    style = MaterialTheme.typography.bodyMedium,
                    color = LittleCallColors.MutedSlate,
                    textAlign = TextAlign.Center,
                )
                Spacer(modifier = Modifier.height(14.dp))
                Surface(
                    color = LittleCallColors.ParentBlueSoft,
                    shape = RoundedCornerShape(18.dp),
                    border = BorderStroke(1.5.dp, LittleCallColors.ParentBlueBorder),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Box(
                        modifier = Modifier.padding(vertical = 14.dp),
                        contentAlignment = Alignment.Center,
                    ) {
                        Text(
                            text = challenge.questionText,
                            fontSize = 30.sp,
                            fontWeight = FontWeight.Black,
                            color = LittleCallColors.ParentBlue,
                        )
                    }
                }
                Spacer(modifier = Modifier.height(14.dp))
                OutlinedTextField(
                    value = answerInput,
                    onValueChange = { value ->
                        if (value.all { it.isDigit() }) {
                            answerInput = value
                            errorMessage = null
                        }
                    },
                    label = { Text("Your Answer") },
                    singleLine = true,
                    isError = errorMessage != null,
                    shape = RoundedCornerShape(14.dp),
                    keyboardOptions = KeyboardOptions(
                        keyboardType = KeyboardType.Number,
                        imeAction = ImeAction.Done,
                    ),
                    keyboardActions = KeyboardActions(onDone = { submit() }),
                    modifier = Modifier.fillMaxWidth(),
                )
                if (errorMessage != null) {
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = errorMessage!!,
                        color = MaterialTheme.colorScheme.error,
                        style = MaterialTheme.typography.bodySmall,
                        fontWeight = FontWeight.SemiBold,
                    )
                }
            }
        },
        confirmButton = {
            Button(
                onClick = { submit() },
                enabled = answerInput.isNotBlank(),
                shape = RoundedCornerShape(14.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = LittleCallColors.ParentBlue,
                    contentColor = Color.White,
                ),
            ) {
                Text("Unlock", fontWeight = FontWeight.Bold)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel", color = LittleCallColors.MutedSlate, fontWeight = FontWeight.SemiBold)
            }
        },
    )
}
