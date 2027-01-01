// The site works without this file; it adds the photo viewer and prevents sending a message twice.

const dialog = document.querySelector('.photo-dialog');
if (dialog) {
  const links = [...document.querySelectorAll('.gallery a')];
  const image = dialog.querySelector('img');
  let index = 0;

  const show = newIndex => {
    index = (newIndex + links.length) % links.length;
    image.src = links[index].href;
    image.alt = links[index].querySelector('img').alt;
    dialog.querySelector('[data-number]').textContent = index + 1;
  };

  links.forEach((link, i) => link.addEventListener('click', event => {
    if (event.ctrlKey || event.metaKey || event.shiftKey) {
      return;
    }
    event.preventDefault();
    show(i);
    dialog.showModal();
  }));

  dialog.querySelectorAll('[data-step]').forEach(button => {
    button.hidden = links.length < 2;
    button.addEventListener('click', () => show(index + Number(button.dataset.step)));
  });
  dialog.querySelector('[data-close]').addEventListener('click', () => dialog.close());
  dialog.addEventListener('keydown', event => {
    const step = { ArrowLeft: -1, ArrowRight: 1 }[event.key];
    if (step) {
      show(index + step);
    }
  });
}

const form = document.querySelector('.contact-form form');
if (form) {
  const button = form.querySelector('[type=submit]');
  form.addEventListener('submit', () => { button.disabled = true; });
  // When the visitor comes back with the browser's back button
  window.addEventListener('pageshow', () => { button.disabled = false; });
  form.querySelector('[aria-invalid]')?.focus();
}
