import {
  Alert,
  Box,
  Button,
  CircularProgress,
  Container,
  FormControl,
  InputLabel,
  MenuItem,
  Paper,
  Select,
  Stack,
  Switch,
  Table,
  TableBody,
  TableCell,
  TableContainer,
  TableHead,
  TableRow,
  TextField,
  ToggleButton,
  ToggleButtonGroup,
  Typography,
} from '@mui/material';
import { useCatalog } from '../../hooks/useCatalog';
import { StatusMessage } from '../atoms/StatusMessage';
import type { Role } from '../../types';

export function Catalog({
  role,
  onSignOut,
}: {
  role: Role;
  onSignOut: () => void;
}) {
  const {
    input,
    category,
    page,
    hidden,
    waiting,
    changeInput,
    changeCategory,
    changeView,
    previousPage,
    nextPage,
    data,
    isFetching,
    searchError,
    visibilityError,
    isUpdatingVisibility,
    updateVisibility,
  } = useCatalog();
  return (
    <Container maxWidth="lg" sx={{ py: 4 }}>
      <Stack
        direction="row"
        justifyContent="space-between"
        alignItems="center"
        mb={4}
      >
        <Box>
          <Typography variant="h4" component="h1">
            SearchHub
          </Typography>
          <Typography color="text.secondary">
            Product catalog · {role.toLowerCase()}
          </Typography>
        </Box>
        <Button onClick={onSignOut}>Sign out</Button>
      </Stack>
      <Stack direction={{ xs: 'column', sm: 'row' }} spacing={2} mb={3}>
        <TextField
          label="Product name prefix"
          value={input}
          inputProps={{ maxLength: 80 }}
          onChange={(e) => changeInput(e.target.value)}
          fullWidth
        />
        <FormControl sx={{ minWidth: 200 }}>
          <InputLabel id="category-label">Category</InputLabel>
          <Select
            labelId="category-label"
            label="Category"
            value={category}
            onChange={(e) => changeCategory(e.target.value)}
          >
            <MenuItem value="">All categories</MenuItem>
            <MenuItem value="TOOLS">Tools</MenuItem>
            <MenuItem value="OFFICE">Office</MenuItem>
            <MenuItem value="ELECTRONICS">Electronics</MenuItem>
          </Select>
        </FormControl>
      </Stack>
      {role === 'ADMIN' && (
        <ToggleButtonGroup
          exclusive
          value={hidden ? 'hidden' : 'active'}
          aria-label="Product visibility"
          onChange={(_, value: string | null) => changeView(value)}
          sx={{ mb: 2 }}
        >
          <ToggleButton value="active">Active products</ToggleButton>
          <ToggleButton value="hidden">Hidden products</ToggleButton>
        </ToggleButtonGroup>
      )}
      {visibilityError && <StatusMessage message={visibilityError} />}
      {(waiting || isFetching) && (
        <Stack
          direction="row"
          spacing={1}
          alignItems="center"
          my={2}
          role="status"
        >
          <CircularProgress size={18} />
          <Typography>Loading products…</Typography>
        </Stack>
      )}
      {!waiting && searchError && <StatusMessage message={searchError} />}
      {!waiting && data && (
        <>
          <Typography sx={{ my: 2 }} aria-live="polite">
            {data.total} products found
          </Typography>
          {data.items.length === 0 ? (
            <Alert severity="info">No products found for this page.</Alert>
          ) : (
            <TableContainer component={Paper}>
              <Table aria-label="Products">
                <TableHead>
                  <TableRow>
                    <TableCell>Name</TableCell>
                    <TableCell>Category</TableCell>
                    <TableCell align="right">Price</TableCell>
                    {role === 'ADMIN' && <TableCell>Visible</TableCell>}
                  </TableRow>
                </TableHead>
                <TableBody>
                  {data.items.map((product) => (
                    <TableRow key={product.id}>
                      <TableCell>{product.name}</TableCell>
                      <TableCell>{product.category}</TableCell>
                      <TableCell align="right">
                        {new Intl.NumberFormat('en-US', {
                          style: 'currency',
                          currency: 'USD',
                        }).format(product.priceCents / 100)}
                      </TableCell>
                      {role === 'ADMIN' && (
                        <TableCell>
                          <Switch
                            checked={!hidden}
                            disabled={isUpdatingVisibility}
                            onChange={(_, active) =>
                              updateVisibility(product.id, active)
                            }
                            inputProps={{
                              'aria-label': `Visible ${product.name} ${product.id}`,
                            }}
                          />
                        </TableCell>
                      )}
                    </TableRow>
                  ))}
                </TableBody>
              </Table>
            </TableContainer>
          )}
          <Stack direction="row" alignItems="center" spacing={2} mt={2}>
            <Button disabled={page === 0 || isFetching} onClick={previousPage}>
              Previous
            </Button>
            <Typography>
              Page {page + 1} of {Math.max(1, data.totalPages)}
            </Typography>
            <Button
              disabled={page + 1 >= data.totalPages || isFetching}
              onClick={nextPage}
            >
              Next
            </Button>
          </Stack>
        </>
      )}
    </Container>
  );
}
