.class public final Llocal/vlad/dotkey/Launch;
.super Landroid/app/Activity;

.method public constructor <init>()V
    .locals 0
    invoke-direct {p0}, Landroid/app/Activity;-><init>()V
    return-void
.end method

.method protected onCreate(Landroid/os/Bundle;)V
    .locals 2
    invoke-super {p0, p1}, Landroid/app/Activity;->onCreate(Landroid/os/Bundle;)V
    # Only the ChatGPT package can receive this fixed public URL.
    :link
    const-string v0, "https://chatgpt.com/dots"
    invoke-static {v0}, Landroid/net/Uri;->parse(Ljava/lang/String;)Landroid/net/Uri;
    move-result-object v0
    new-instance v1, Landroid/content/Intent;
    const-string p1, "android.intent.action.VIEW"
    invoke-direct {v1, p1, v0}, Landroid/content/Intent;-><init>(Ljava/lang/String;Landroid/net/Uri;)V
    const-string v0, "com.openai.chatgpt"
    invoke-virtual {v1, v0}, Landroid/content/Intent;->setPackage(Ljava/lang/String;)Landroid/content/Intent;
    const v0, 0x10000000
    invoke-virtual {v1, v0}, Landroid/content/Intent;->addFlags(I)Landroid/content/Intent;
    invoke-virtual {p0, v1}, Landroid/app/Activity;->startActivity(Landroid/content/Intent;)V
    :linked
    .catch Landroid/content/ActivityNotFoundException; {:link .. :linked} :fallback
    .catch Ljava/lang/SecurityException; {:link .. :linked} :fallback
    goto :done
    :fallback
    move-exception v0
    :begin
    invoke-virtual {p0}, Landroid/app/Activity;->getPackageManager()Landroid/content/pm/PackageManager;
    move-result-object v0
    const-string v1, "com.openai.chatgpt"
    invoke-virtual {v0, v1}, Landroid/content/pm/PackageManager;->getLaunchIntentForPackage(Ljava/lang/String;)Landroid/content/Intent;
    move-result-object v0
    if-eqz v0, :missing
    invoke-virtual {p0, v0}, Landroid/app/Activity;->startActivity(Landroid/content/Intent;)V
    :end
    .catch Landroid/content/ActivityNotFoundException; {:begin .. :end} :failed
    .catch Ljava/lang/SecurityException; {:begin .. :end} :failed
    goto :done
    :failed
    move-exception v0
    :missing
    const-string v0, "Cannot open ChatGPT. Install or enable the official OpenAI app in this profile."
    const/4 v1, 0x1
    invoke-static {p0, v0, v1}, Landroid/widget/Toast;->makeText(Landroid/content/Context;Ljava/lang/CharSequence;I)Landroid/widget/Toast;
    move-result-object v0
    invoke-virtual {v0}, Landroid/widget/Toast;->show()V
    :done
    invoke-virtual {p0}, Landroid/app/Activity;->finish()V
    return-void
.end method
