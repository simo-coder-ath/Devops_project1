const { test, expect } = require("@playwright/test");


test("ajouter un utilisateur, verifier la persistance, le supprimer", async ({ page }) => {
  
  
  
    const email = `e2e-${Date.now()}@mail.com`;

  await page.goto("/");

  
  await page.fill("#nom", "Alice E2E");
 
 
  await page.fill("#email", email);
 
 
  await page.selectOption("#role", "ADMIN");
 
 
 
 
 
 
 
  await page.click("#save-btn");

 
 
 
 
 
 
  await expect(page.locator("#message")).toContainText("Utilisateur créé");
  await expect(page.locator("#users-body")).toContainText(email);




  await page.reload();
  
  
  
  const row = page.locator("#users-body tr", { hasText: email });
  
  
  
  await expect(row).toBeVisible();
  
  
  
  
  
  
  await expect(row).toContainText("ADMIN");








  
  page.once("dialog", (dialog) => dialog.accept());
 
 
 
 
 
  await row.getByRole("button", { name: "Supprimer" }).click();
  
  
  
  await expect(page.locator("#users-body")).not.toContainText(email);






});