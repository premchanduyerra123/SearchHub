import { useEffect, useState } from 'react';
import { useMutation, useQuery, useQueryClient } from '@tanstack/react-query';
import { errorMessage, search, setVisibility } from '../services/api';

export function useCatalog() {
  const [input, setInput] = useState('');
  const [debounced, setDebounced] = useState('');
  const [category, setCategory] = useState('');
  const [page, setPage] = useState(0);
  const [hidden, setHidden] = useState(false);
  const client = useQueryClient();

  useEffect(() => {
    const timer = setTimeout(() => setDebounced(input), 300);
    return () => clearTimeout(timer);
  }, [input]);

  const waiting = input !== debounced;
  const query = useQuery({
    queryKey: ['products', debounced, category, page, hidden],
    queryFn: ({ signal }) => search(debounced, category, page, hidden, signal),
    enabled: !waiting,
    retry: false,
  });
  const mutation = useMutation({
    mutationFn: setVisibility,
    onSuccess: () => client.invalidateQueries({ queryKey: ['products'] }),
  });

  function changeInput(value: string) {
    setInput(value);
    setPage(0);
  }

  function changeCategory(value: string) {
    setCategory(value);
    setPage(0);
  }

  function changeView(value: string | null) {
    if (value !== null) {
      setHidden(value === 'hidden');
      setPage(0);
    }
  }

  return {
    input,
    category,
    page,
    hidden,
    waiting,
    changeInput,
    changeCategory,
    changeView,
    previousPage: () => setPage((current) => current - 1),
    nextPage: () => setPage((current) => current + 1),
    data: query.data,
    isFetching: query.isFetching,
    searchError: query.isError ? errorMessage(query.error) : null,
    visibilityError: mutation.isError ? errorMessage(mutation.error) : null,
    isUpdatingVisibility: mutation.isPending,
    updateVisibility: (id: string, active: boolean) =>
      mutation.mutate({ id, active }),
  };
}
