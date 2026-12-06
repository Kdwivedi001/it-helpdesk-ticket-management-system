'use strict';
const search = document.querySelector('#search');
search?.addEventListener('input', () => {
  const query = search.value.trim().toLowerCase();
  document.querySelectorAll('#tickets tr').forEach(row => {
    row.hidden = !row.textContent.toLowerCase().includes(query);
  });
});
