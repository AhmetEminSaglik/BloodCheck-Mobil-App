import React, { createContext, useContext, useEffect, useState } from 'react';
import translations from './translations';

// Secilen dil localStorage'da tutulur; ilk girisde tarayici dili Turkce ise TR acilir.
const LANG_KEY = 'lang';
export const LANGUAGES = ['tr', 'en'];

function initialLanguage() {
  const saved = localStorage.getItem(LANG_KEY);
  if (LANGUAGES.includes(saved)) return saved;
  const browser = (navigator.language || '').toLowerCase();
  return browser.startsWith('tr') ? 'tr' : 'en';
}

const LanguageContext = createContext(null);

export function LanguageProvider({ children }) {
  const [lang, setLangState] = useState(initialLanguage);

  useEffect(() => {
    document.documentElement.lang = lang;
  }, [lang]);

  const setLang = (value) => {
    localStorage.setItem(LANG_KEY, value);
    setLangState(value);
  };

  // t('anahtar', { degisken }) -> secili dildeki metin; yoksa Ingilizcesi, o da yoksa anahtarin kendisi
  const t = (key, vars) => {
    let text = (translations[lang] && translations[lang][key]) || translations.en[key] || key;
    if (vars) {
      Object.keys(vars).forEach((name) => {
        text = text.replace(`{${name}}`, vars[name]);
      });
    }
    return text;
  };

  return (
    <LanguageContext.Provider value={{ lang, setLang, t }}>
      {children}
    </LanguageContext.Provider>
  );
}

export function useLanguage() {
  return useContext(LanguageContext);
}
