"""Cuts the full grabs (1280x800, GUI scale 2) into the pictures the docs use.
  python3 tools/docs-guide/crops.py RAW_FOLDER
RAW_FOLDER holds the full grabs named as in SHOTS.md; the results go to docs/.gitbook/assets/."""
import os, sys
from PIL import Image

STEP = (240, 0, 1040, 580)
CHAT = 664
CROPS = {
    # name: (raw grab, box or None for the whole picture)
    'hero.png': ('17-alert', (0, 0, 1280, 760)),
    'setup-reminder.png': ('01-join', (0, 640, CHAT, 728)),
    'tour-aggressive.png': ('03-tour1', STEP),
    'tour-hide-mode.png': ('05-tour3', STEP),
    'tour-score.png': ('06-tour4', STEP),
    'tour-finish.png': ('08-finish', (240, 0, 1040, 800)),
    'command-status.png': ('09-status', (0, 500, CHAT, 728)),
    'plugins-real.png': ('10-pl-real', (0, 655, CHAT, 725)),
    'tab-real.png': ('11-tab-real', (0, 520, 300, 800)),
    'tab-hidden.png': ('12-tab-hidden', (0, 520, 300, 800)),
    'f3-brand-before.png': ('02-f3-before', (880, 0, 1280, 56)),
    'f3-brand-after.png': ('13-f3-after', (880, 0, 1280, 56)),
    'plugins-unknown-command.png': ('14-pl-unknown-command', (0, 670, CHAT, 725)),
    'plugins-empty.png': ('14-pl-empty', (0, 695, CHAT, 725)),
    'plugins-fake-list.png': ('14-pl-fake-list', (0, 650, CHAT, 725)),
    'plugins-permission-denied.png': ('14-pl-permission-denied', (0, 650, CHAT, 725)),
    'commands-blocked.png': ('15-blocked', (0, 548, CHAT, 728)),
    'alert-chat.png': ('17-alert', (0, 570, CHAT, 725)),
    'alert-honeypot.png': ('18-honeypot', (0, 650, CHAT, 725)),
    'alert-kick.png': ('19-kick', (240, 200, 1040, 520)),
}

raw = sys.argv[1]
out = os.path.join(os.path.dirname(__file__), '..', '..', 'docs', '.gitbook', 'assets')
os.makedirs(out, exist_ok=True)
for name, (src, box) in CROPS.items():
    im = Image.open(os.path.join(raw, src + '.png')).convert('RGB')
    (im.crop(box) if box else im).save(os.path.join(out, name))
    print(name)
