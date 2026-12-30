# Push this project to GitHub (AhmedAlmaaini) — exact steps

A local Git history with logical commits has already been created in this
folder. You only need to create the empty GitHub repository and push.

## 1. Create the repository on GitHub
1. Sign in to https://github.com/AhmedAlmaaini
2. **+ → New repository** → name: `FitZone-Gym-App`
3. Leave README / .gitignore / license **unchecked** (this repo already has
   files and history), visibility: **Public**.
4. Create repository.

## 2. Push from this folder (PowerShell)
```powershell
cd "C:\Users\alma8\OneDrive\المستندات\Default Project\FitZone-Gym-App"
git config user.name "Ahmed Talal AL-Maaini"
git config user.email "YOUR_GITHUB_ACCOUNT_EMAIL"
git remote add origin https://github.com/AhmedAlmaaini/FitZone-Gym-App.git
git branch -M main
git push -u origin main
```
> Note: the last commits were authored with a placeholder email. If you set
> your real GitHub email before pushing, the commits will show under your
> profile only if the email matches your GitHub account email. To rewrite
> all commits to your email: `git rebase --root --exec "git commit --amend --no-edit --reset-author" -i` — or simply make your next commits with the correct config; the history is what matters for marking.

## 3. Add the teaching team as collaborators
On GitHub: repo **Settings → Collaborators → Add people**, enter each
teacher's GitHub username (or email) and take **Accept invitation**.
Send them the repository link.

## 4. Evidence for the report (Version Control section)
- Repository front page screenshot (files/commits tab)
- `git log --oneline` output (commit history)
- Report link: https://github.com/AhmedAlmaaini/FitZone-Gym-App
