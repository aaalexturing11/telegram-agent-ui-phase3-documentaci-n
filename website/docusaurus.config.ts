import {themes as prismThemes} from 'prism-react-renderer';
import type {Config} from '@docusaurus/types';
import type * as Preset from '@docusaurus/preset-classic';

/** GitHub Pages (proyecto): https://{owner}.github.io/{repo}/ */
function githubRepoOwner(): string {
  return process.env.GITHUB_REPOSITORY_OWNER ?? 'oraclebot';
}

function githubRepoSlug(): string {
  const full = process.env.GITHUB_REPOSITORY;
  if (full?.includes('/')) {
    return full.split('/')[1] ?? 'telegram-agent-ui-phase3';
  }
  return 'telegram-agent-ui-phase3';
}

const repoOwner = githubRepoOwner();
const repoSlug = githubRepoSlug();

const config: Config = {
  title: 'Telegram Agent UI',
  tagline: 'Fase 3 · Spring Boot, Telegram y chat web',
  favicon: 'img/favicon.ico',

  future: {
    v4: true,
  },

  themes: ['@docusaurus/theme-mermaid'],

  markdown: {
    mermaid: true,
  },

  url: `https://${repoOwner}.github.io`,
  baseUrl: `/${repoSlug}/`,

  organizationName: repoOwner,
  projectName: repoSlug,

  onBrokenLinks: 'throw',

  i18n: {
    defaultLocale: 'es',
    locales: ['es'],
  },

  presets: [
    [
      'classic',
      {
        docs: {
          sidebarPath: './sidebars.ts',
          routeBasePath: 'docs',
        },
        blog: false,
        theme: {
          customCss: './src/css/custom.css',
        },
      } satisfies Preset.Options,
    ],
  ],

  themeConfig: {
    image: 'img/docusaurus-social-card.jpg',
    colorMode: {
      respectPrefersColorScheme: true,
    },
    navbar: {
      title: 'Telegram Agent UI',
      logo: {
        alt: 'Logo',
        src: 'img/logo.svg',
      },
      items: [
        {
          type: 'docSidebar',
          sidebarId: 'tutorialSidebar',
          position: 'left',
          label: 'Guía',
        },
      ],
    },
    footer: {
      style: 'dark',
      links: [
        {
          title: 'Guía',
          items: [
            {
              label: 'Introducción',
              to: '/docs/intro',
            },
            {
              label: 'Ejecutar y UI',
              to: '/docs/ejecutar-y-ui',
            },
          ],
        },
      ],
      copyright: `Documentación del proyecto · ${new Date().getFullYear()}`,
    },
    prism: {
      theme: prismThemes.github,
      darkTheme: prismThemes.dracula,
      additionalLanguages: ['bash', 'properties'],
    },
  } satisfies Preset.ThemeConfig,
};

export default config;
