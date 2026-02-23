import smtplib
from email.message import EmailMessage
try:
    msg = EmailMessage()
    msg.set_content('Test email from script')
    msg['Subject'] = 'Test Email'
    msg['From'] = 'fragrancelane.online@gmail.com'
    msg['To'] = 'fragrancelane.online@gmail.com'
    s = smtplib.SMTP('smtp.gmail.com', 587)
    s.starttls()
    s.login('fragrancelane.online@gmail.com', 'brlmsrehoanpfnhj')
    s.send_message(msg)
    s.quit()
    print("Email sent successfully")
except Exception as e:
    print(f"Failed: {e}")
