import MainLayout from 'Frontend/views/MainLayout.js';
import { lazy } from 'react';
import { createBrowserRouter, RouteObject } from 'react-router-dom';

const HomeView = lazy(async () => import('Frontend/views/home/HomeView.js'));
const AboutView = lazy(async () => import('Frontend/views/about/AboutView.js'));
const ProjectsView = lazy(async () => import('Frontend/views/projects/ProjectsView.js'));

export const routes = [
  {
    element: <MainLayout />,
    handle: { title: 'Tig Welding' },
    children: [
      { path: '/', element: <HomeView />, handle: { title: 'Home' } },
      { path: '/projects', element: <ProjectsView />, handle: { title: 'Projects' } },
      { path: '/about', element: <AboutView />, handle: { title: 'About' } },
    ],
  },
] as RouteObject[];

export default createBrowserRouter(routes);
